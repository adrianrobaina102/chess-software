package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.usecases.GetMatchUseCase;

public class GetMatchEndPoint implements EndPoint{
    private final GetMatchUseCase useCase;
    private final Gson gson;

    public GetMatchEndPoint(GetMatchUseCase useCase, Gson gson) {
        this.useCase = useCase;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/matches", this::handle);
    }

    private void handle(Context ctx) {
        Match match = CreateMatchEndPoint.parseMatch(ctx, gson);
        if (match == null) return;
        CreateMatchEndPoint.writeResponse(ctx, gson, useCase.execute(match.code()));
    }
}
