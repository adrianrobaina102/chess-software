package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.board.GetGameStatusOperation;

public class GetGameStatusEndPoint implements EndPoint {
    private final Gson gson;
    private final GetGameStatusOperation operation;

    public GetGameStatusEndPoint(Gson gson, GetGameStatusOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/board/status", this::handle);
    }

    private void handle(Context context) {
        String input = context.queryParam("board");
        context.contentType("application/json").result(gson.toJson(operation.execute(input)));
    }
}
