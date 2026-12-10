package software.ulpgc.chess.architecture.operations.draw;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.model.input.FinishMatchInput;
import software.ulpgc.chess.architecture.model.input.RespondDrawInput;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.operations.match.FinishMatchOperation;
import software.ulpgc.chess.architecture.ports.MatchListener;
import software.ulpgc.chess.architecture.ports.MatchStore;

import java.util.Objects;

public class RespondDrawOperation implements Operation<RespondDrawInput, Output<Match>> {
    private final MatchStore store;
    private final MatchListener listener;
    private final FinishMatchOperation finishMatchOperation;

    public RespondDrawOperation(MatchStore store, MatchListener listener, FinishMatchOperation finishMatchOperation) {
        this.store = store;
        this.listener = listener;
        this.finishMatchOperation = finishMatchOperation;
    }

    @Override
    public Output<Match> execute(RespondDrawInput input) {
        if (isInvalid(input)) {
            return Output.badRequest("Match ID and player ID are required");
        }
        return store.findById(input.idMatch())
                .map(match -> processResponse(match, input))
                .orElseGet(() -> Output.notFound("Match not found"));
    }

    private boolean isInvalid(RespondDrawInput input) {
        return input == null
                || input.idMatch() == null || input.idMatch().isBlank()
                || input.playerId() == null || input.playerId().isBlank();
    }

    private Output<Match> processResponse(Match match, RespondDrawInput input) {
        if (match.status() != MatchStatus.PLAYING || match.drawOfferedBy() == null) {
            return Output.conflict("No pending draw offer");
        }
        if (!isParticipant(match, input.playerId())) {
            return Output.badRequest("Player does not belong to this match");
        }
        if (Objects.equals(match.drawOfferedBy(), input.playerId())) {
            return Output.conflict("Cannot respond to your own draw offer");
        }

        Match cleared = match.withDrawOfferedBy(null);
        store.save(cleared);
        if (input.accept()) {
            return finishMatchOperation.execute(new FinishMatchInput(match.idMatch(), null));
        }
        listener.onMatchUpdated(cleared);
        return Output.ok(cleared);
    }

    private boolean isParticipant(Match match, String playerId) {
        return Objects.equals(playerId, match.whitePlayerId())
                || Objects.equals(playerId, match.blackPlayerId());
    }
}
