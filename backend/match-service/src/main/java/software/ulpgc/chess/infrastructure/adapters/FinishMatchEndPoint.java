package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.FinishMatchInput;
import software.ulpgc.chess.architecture.usecases.FinishMatchUseCase;

public class FinishMatchEndPoint implements EndPoint {
    private final FinishMatchUseCase useCase;
    private final Gson gson;

    public FinishMatchEndPoint(FinishMatchUseCase useCase, Gson gson) {
        this.useCase = useCase;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/matches/finish", this::handle);
    }

    private void handle(Context ctx) {
        FinishMatchInput input = parseInput(ctx);
        if (input == null) return;
        CreateMatchEndPoint.writeResponse(ctx, gson, useCase.execute(input));
    }

    private FinishMatchInput parseInput(Context ctx) {
        try {
            return gson.fromJson(ctx.body(), FinishMatchInput.class);
        } catch (JsonSyntaxException e) {
            ctx.status(400).result("Invalid JSON");
            return null;
        }
    }
}
