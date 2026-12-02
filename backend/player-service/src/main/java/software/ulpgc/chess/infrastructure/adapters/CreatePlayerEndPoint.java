package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.CreatePlayerInput;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.usecases.CreatePlayerUseCase;
import software.ulpgc.chess.architecture.usecases.Output;

import java.util.Map;

public class CreatePlayerEndPoint implements EndPoint {
    private final CreatePlayerUseCase useCase;
    private final Gson gson;

    public CreatePlayerEndPoint(CreatePlayerUseCase useCase, Gson gson) {
        this.useCase = useCase;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/players", ctx -> handle(ctx));
    }

    private void handle(Context ctx) {
        CreatePlayerInput input = parseInput(ctx);
        if (input == null) return;
        writeResponse(ctx, gson, useCase.execute(input));
    }

    private CreatePlayerInput parseInput(Context ctx) {
        try {
            CreatePlayerInput input = gson.fromJson(ctx.body(), CreatePlayerInput.class);
            if (input == null) {
                ctx.status(400).contentType("application/json").result(gson.toJson(Map.of("error", "Empty request body")));
            }
            return input;
        } catch (JsonSyntaxException e) {
            ctx.status(400).contentType("application/json").result(gson.toJson(Map.of("error", "Invalid JSON body")));
            return null;
        }
    }

    static void writeResponse(Context ctx, Gson gson, Output<Player> output) {
        Object payload = output.isSuccess() ? output.result() : Map.of("error", output.error());
        ctx.status(output.status()).contentType("application/json").result(gson.toJson(payload));
    }
}
