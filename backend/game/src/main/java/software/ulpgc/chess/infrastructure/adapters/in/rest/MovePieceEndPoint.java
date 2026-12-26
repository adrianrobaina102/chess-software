package software.ulpgc.chess.infrastructure.adapters.in.rest;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.board.MovePieceOperation;
import software.ulpgc.chess.architecture.operations.board.MovePieceOperation.Input;

public class MovePieceEndPoint implements EndPoint {
    private final MovePieceOperation operation;

    public MovePieceEndPoint(MovePieceOperation operation) {
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/board/move", this::handle);
    }

    private void handle(Context context) {
        String board = context.queryParam("board");
        String move = context.queryParam("move");
        context.result(operation.execute(new Input(board, move)));
    }
}
