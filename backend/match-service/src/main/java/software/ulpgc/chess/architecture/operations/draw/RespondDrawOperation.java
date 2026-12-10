package software.ulpgc.chess.architecture.operations.draw;

import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.operations.match.FinishMatchOperation;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.input.RespondDrawInput;
import software.ulpgc.chess.architecture.ports.MatchListener;
import software.ulpgc.chess.architecture.ports.MatchStore;

public class RespondDrawOperation implements Operation<RespondDrawInput, Output<Match>>{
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
        return null;
    }
}
