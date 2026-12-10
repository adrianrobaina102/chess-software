package software.ulpgc.chess.architecture.operations.draw;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.model.input.OfferDrawInput;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.ports.MatchListener;
import software.ulpgc.chess.architecture.ports.MatchStore;

import java.util.Objects;

public class OfferDrawOperation implements Operation<OfferDrawInput, Output<Match>> {
    private final MatchStore store;
    private final MatchListener listener;

    public OfferDrawOperation(MatchStore store, MatchListener listener) {
        this.store = store;
        this.listener = listener;
    }

    @Override
    public Output<Match> execute(OfferDrawInput input) {
        if (isInvalid(input)) {
            return Output.badRequest("Match ID and player ID are required");
        }
        return store.findById(input.idMatch())
                .map(match -> processOffer(match, input))
                .orElseGet(() -> Output.notFound("Match not found"));
    }

    private boolean isInvalid(OfferDrawInput input) {
        return input == null
                || input.idMatch() == null || input.idMatch().isBlank()
                || input.playerId() == null || input.playerId().isBlank();
    }

    private Output<Match> processOffer(Match match, OfferDrawInput input) {
        if (match.status() != MatchStatus.PLAYING) {
            return Output.conflict("Match is not playing");
        }
        if (!isParticipant(match, input.playerId())) {
            return Output.badRequest("Player does not belong to this match");
        }
        if (Objects.equals(match.drawOfferedBy(), input.playerId())) {
            return Output.conflict("Draw already offered");
        }
        Match updated = match.withDrawOfferedBy(input.playerId());
        store.save(updated);
        listener.onMatchUpdated(updated);
        return Output.ok(updated);
    }

    private boolean isParticipant(Match match, String playerId) {
        return Objects.equals(playerId, match.whitePlayerId())
                || Objects.equals(playerId, match.blackPlayerId());
    }
}
