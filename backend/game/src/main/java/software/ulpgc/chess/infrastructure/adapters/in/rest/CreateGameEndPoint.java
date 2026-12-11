package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.game.CreateGameOperation;

public class CreateGameEndPoint implements EndPoint {
    private final Gson gson;
    private final CreateGameOperation operation;

    public CreateGameEndPoint(Gson gson, CreateGameOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/games", this::handle);
    }

    private void handle(Context context) {
        context.status(201).contentType("application/json").result(gson.toJson(operation.execute()));
    }
}
