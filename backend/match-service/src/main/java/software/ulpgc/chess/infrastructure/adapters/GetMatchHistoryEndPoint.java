package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.usecases.GetMatchHistoryUseCase;

public class GetMatchHistoryEndPoint implements EndPoint {
    private final GetMatchHistoryUseCase useCase;
    private final Gson gson;

    public GetMatchHistoryEndPoint(GetMatchHistoryUseCase useCase, Gson gson) {
        this.useCase = useCase;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/matches/history/{playerId}", this::handle);
    }

    private void handle(Context ctx) {
        String playerId = ctx.pathParam("playerId");
        CreateMatchEndPoint.writeResponse(ctx, gson, useCase.execute(playerId));
    }
}
