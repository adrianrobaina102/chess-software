package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.input.CreatePlayerInput;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.operations.CreatePlayerOperation;
import software.ulpgc.chess.architecture.operations.Output;

import java.util.Map;

public class CreatePlayerEndPoint implements EndPoint {
    private final CreatePlayerOperation operation;
    private final Gson gson;

    public CreatePlayerEndPoint(CreatePlayerOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/players", ctx -> handle(ctx));
    }

    private void handle(Context ctx) {
        CreatePlayerInput input = parseBody(ctx, gson, CreatePlayerInput.class);
        if (input == null) return;
        writeResponse(ctx, gson, operation.execute(input));
    }

    static void writeResponse(Context ctx, Gson gson, Output<Player> output) {
        Object payload = output.isSuccess() ? output.result() : Map.of("error", output.error());
        ctx.status(output.status()).contentType("application/json").result(gson.toJson(payload));
    }
}
