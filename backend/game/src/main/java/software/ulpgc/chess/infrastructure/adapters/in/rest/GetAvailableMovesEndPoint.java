package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.board.GetAvailableMovesOperation;

public class GetAvailableMovesEndPoint implements EndPoint {
    private final GetAvailableMovesOperation operation;
    private final Gson gson;

    public GetAvailableMovesEndPoint(GetAvailableMovesOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/board/moves", this::handle);
    }

    private void handle(Context context) {
        GetAvailableMovesOperation.Input input = new GetAvailableMovesOperation.Input(
                context.queryParam("board"),
                context.queryParam("square")
        );
        context.contentType("application/json").result(gson.toJson(operation.execute(input)));
    }
}
