package software.ulpgc.chess.infrastructure.adapters.in.rest;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.board.GetInitialBoardOperation;

public class GetInitialBoardEndPoint implements EndPoint {
    private final GetInitialBoardOperation operation;
    private final Context context;
    public GetInitialBoardEndPoint(GetInitialBoardOperation operation, Context context) {
        this.operation = operation;
        this.context = context;
    }
    @Override
    public void execute() {
        this.context.result(operation.execute());
    }
}
