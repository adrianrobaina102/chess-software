package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.usecases.CreateMatchUseCase;
import software.ulpgc.chess.architecture.usecases.Output;

import java.util.Map;

public class CreateMatchEndPoint implements EndPoint{
    private final CreateMatchUseCase useCase;
    private final Gson gson;

    public CreateMatchEndPoint(CreateMatchUseCase useCase, Gson gson) {
        this.useCase = useCase;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/matches", this::handle);
    }

    private void handle(Context ctx) {
        Match match = parseMatch(ctx, gson);
        if (match == null) return;
        writeResponse(ctx, gson, useCase.execute(match.whitePlayerId()));
    }

    static Match parseMatch(Context ctx, Gson gson) {
        try {
            Match match = gson.fromJson(ctx.body(), Match.class);
            if (match == null) {
                ctx.status(400).contentType("application/json").result(gson.toJson(Map.of("error", "Empty request body")));
            }
            return match;
        } catch (JsonSyntaxException e) {
            ctx.status(400).contentType("application/json").result(gson.toJson(Map.of("error", "Invalid JSON body")));
            return null;
        }
    }

    static void writeResponse(Context ctx, Gson gson, Output<Match> output) {
        Object payload = output.isSuccess() ? output.result() : Map.of("error", output.error());
        ctx.status(output.status()).contentType("application/json").result(gson.toJson(payload));
    }
}
