package software.ulpgc.chess.infrastructure.adapters.in.rest;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.board.MovePieceOperation;
import software.ulpgc.chess.architecture.operations.board.MovePieceOperation.Input;

public class MovePieceEndPoint implements EndPoint {
    private final MovePieceOperation operation;
    private final Context context;

    public MovePieceEndPoint(MovePieceOperation operation, Context context) {
        this.operation = operation;
        this.context = context;
    }

    @Override
    public void execute() {
        String board = context.queryParam("board");
        String move = context.queryParam("move");

        String result = operation.execute(new Input(board, move));

        context.result(result);
    }
}
