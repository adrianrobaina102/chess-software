package software.ulpgc.chess.infrastructure.adapters.in.rest;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.board.GetInitialBoardOperation;

public class GetInitialBoardEndPoint implements EndPoint {
    private final GetInitialBoardOperation operation;

    public GetInitialBoardEndPoint(GetInitialBoardOperation operation) {
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/board/initial", this::handle);
    }

    private void handle(Context context) {
        context.result(operation.execute());
    }
}
