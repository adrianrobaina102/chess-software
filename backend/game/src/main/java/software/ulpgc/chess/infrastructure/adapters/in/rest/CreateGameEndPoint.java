package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.game.CreateGameOperation;

public class CreateGameEndPoint implements EndPoint{
    private final Gson gson;
    private final Context context;
    private final CreateGameOperation operation;

    public CreateGameEndPoint(Gson gson, Context context, CreateGameOperation operation) {
        this.gson = gson;
        this.context = context;
        this.operation = operation;
    }

    @Override
    public void execute() {
        context.status(201).contentType("application/json").result(gson.toJson(operation.execute()));
    }
}
