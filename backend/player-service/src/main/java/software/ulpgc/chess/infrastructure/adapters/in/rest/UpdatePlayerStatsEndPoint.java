package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.MatchOutcome;
import software.ulpgc.chess.architecture.model.input.UpdateStatsInput;
import software.ulpgc.chess.architecture.operations.UpdatePlayerStatsOperation;

import java.util.Map;
import java.util.Optional;

public class UpdatePlayerStatsEndPoint implements EndPoint {
    private final Gson gson;
    private final UpdatePlayerStatsOperation operation;

    public UpdatePlayerStatsEndPoint(Gson gson, UpdatePlayerStatsOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.put("/api/players/stats", this::handle);
    }

    private void handle(Context ctx) {
        String id = Optional.ofNullable(ctx.queryParam("id")).orElse(ctx.queryParam("userId"));
        String rawOutcome = ctx.queryParam("outcome");
        MatchOutcome outcome = null;
        if (rawOutcome != null && !rawOutcome.isBlank()) {
            try {
                outcome = MatchOutcome.valueOf(rawOutcome.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                ctx.status(400).contentType("application/json").result(gson.toJson(Map.of("error", "Invalid outcome")));
                return;
            }
        }
        CreatePlayerEndPoint.writeResponse(ctx, gson, operation.execute(new UpdateStatsInput(id, outcome)));
    }
}
