package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.match.GetMatchHistoryOperation;

public class GetMatchHistoryEndPoint implements EndPoint {
    private final GetMatchHistoryOperation operation;
    private final Gson gson;

    public GetMatchHistoryEndPoint(GetMatchHistoryOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/matches/history/{playerId}", this::handle);
    }

    private void handle(Context ctx) {
        String playerId = ctx.pathParam("playerId");
        CreateMatchEndPoint.writeResponse(ctx, gson, operation.execute(playerId));
    }
}
