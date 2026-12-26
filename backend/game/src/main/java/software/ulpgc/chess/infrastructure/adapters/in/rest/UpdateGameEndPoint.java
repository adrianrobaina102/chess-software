package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.game.PlayMoveOperation;

import java.util.NoSuchElementException;

public class UpdateGameEndPoint implements EndPoint {
    private final Gson gson;
    private final PlayMoveOperation operation;

    public UpdateGameEndPoint(Gson gson, PlayMoveOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.put("/api/games", this::handle);
    }

    private void handle(Context context) {
        String id = context.queryParam("id");
        String move = context.queryParam("move");
        if (isMissing(context, "id", id) || isMissing(context, "move", move)) {
            return;
        }
        try {
            context.status(200).contentType("application/json").result(gson.toJson(operation.execute(new PlayMoveOperation.Input(id, move))));
        } catch (NoSuchElementException e) {
            sendError(context, gson, 404, e.getMessage());
        } catch (IllegalArgumentException e) {
            sendError(context, gson, 400, e.getMessage());
        }
    }

    private boolean isMissing(Context context, String name, String value) {
        if (value == null || value.isBlank()) {
            sendError(context, gson, 400, "Missing required query parameter: " + name);
            return true;
        }
        return false;
    }
}
