package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.game.GetGameOperation;

import java.util.NoSuchElementException;

public class GetGameEndPoint implements EndPoint {
    private final Gson gson;
    private final GetGameOperation operation;

    public GetGameEndPoint(Gson gson, GetGameOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/games", this::handle);
    }

    private void handle(Context context) {
        String id = context.queryParam("id");
        if (id == null || id.isBlank()) {
            sendError(context, gson, 400, "Missing required query parameter: id");
            return;
        }
        try {
            context.status(200).contentType("application/json").result(gson.toJson(operation.execute(id)));
        } catch (NoSuchElementException e) {
            sendError(context, gson, 404, e.getMessage());
        }
    }
}
