package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.game.GetGameOperation;

import java.util.Map;
import java.util.NoSuchElementException;

public class GetGameEndPoint implements EndPoint {
    private final Gson gson;
    private final Context context;
    private final GetGameOperation operation;

    public GetGameEndPoint(Gson gson, Context context, GetGameOperation operation) {
        this.gson = gson;
        this.context = context;
        this.operation = operation;
    }

    @Override
    public void execute() {
        String id = context.queryParam("id");
        if (id == null || id.isBlank()) {
            sendError(400, "Missing required query parameter: id");
            return;
        }
        try {
            context.status(200).contentType("application/json").result(gson.toJson(operation.execute(id)));
        } catch (NoSuchElementException e) {
            sendError(404, e.getMessage());
        }
    }

    private void sendError(int status, String message) {
        context.status(status).contentType("application/json").result(gson.toJson(Map.of("error", message)));
    }
}
