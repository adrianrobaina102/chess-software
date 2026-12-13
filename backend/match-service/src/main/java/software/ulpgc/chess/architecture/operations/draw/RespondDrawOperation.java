package software.ulpgc.chess.architecture.operations.draw;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.input.FinishMatchInput;
import software.ulpgc.chess.architecture.model.input.RespondDrawInput;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.operations.match.FinishMatchOperation;
import software.ulpgc.chess.architecture.ports.out.MatchListener;
import software.ulpgc.chess.architecture.ports.out.MatchStore;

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
        if (input == null || isBlank(input.playerId())) {
            return Output.badRequest("Match ID and player ID are required");
        }
        return withPlayingMatch(store, input.idMatch(), match -> processResponse(match, input));
    }

    private Output<Match> processResponse(Match match, RespondDrawInput input) {
        if (match.drawOfferedBy() == null) return Output.conflict("No pending draw offer");
        if (!match.hasPlayer(input.playerId())) return Output.badRequest("Player does not belong to this match");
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
}
