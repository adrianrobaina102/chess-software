package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.PlayerColor;
import software.ulpgc.chess.architecture.model.input.TickClockInput;
import software.ulpgc.chess.architecture.operations.clock.TickMatchClockOperation;

import java.util.Map;

public class TickMatchClockEndPoint implements EndPoint {
    private final TickMatchClockOperation operation;
    private final Gson gson;

    public TickMatchClockEndPoint(TickMatchClockOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/matches/{id}/tick", this::handle);
    }

    private void handle(Context ctx) {
        String idMatch = ctx.pathParam("id");
        String rawSide = ctx.queryParam("side");
        PlayerColor side = null;
        if (rawSide != null && !rawSide.isBlank()) {
            try {
                side = PlayerColor.valueOf(rawSide.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                ctx.status(400).contentType("application/json").result(gson.toJson(Map.of("error", "Invalid side")));
                return;
            }
        }
        CreateMatchEndPoint.writeResponse(ctx, gson, operation.execute(new TickClockInput(idMatch, side)));
    }
}
