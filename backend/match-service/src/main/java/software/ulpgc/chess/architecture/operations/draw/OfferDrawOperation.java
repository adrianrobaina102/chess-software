package software.ulpgc.chess.architecture.operations.draw;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.input.OfferDrawInput;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.ports.out.MatchListener;
import software.ulpgc.chess.architecture.ports.out.MatchStore;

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
        if (input == null || isBlank(input.playerId())) {
            return Output.badRequest("Match ID and player ID are required");
        }
        return withPlayingMatch(store, input.idMatch(), match -> processOffer(match, input.playerId()));
    }

    private Output<Match> processOffer(Match match, String playerId) {
        if (!match.hasPlayer(playerId)) return Output.badRequest("Player does not belong to this match");
        if (Objects.equals(match.drawOfferedBy(), playerId)) return Output.conflict("Draw already offered");

        Match updated = match.withDrawOfferedBy(playerId);
        store.save(updated);
        listener.onMatchUpdated(updated);
        return Output.ok(updated);
    }
}
