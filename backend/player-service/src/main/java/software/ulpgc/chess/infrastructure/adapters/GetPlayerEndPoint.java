package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.usecases.GetPlayerUseCase;

import java.util.Optional;

public class GetPlayerEndPoint implements EndPoint {
    private final GetPlayerUseCase useCase;
    private final Gson gson;

    public GetPlayerEndPoint(GetPlayerUseCase useCase, Gson gson) {
        this.useCase = useCase;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/players", ctx -> handle(ctx));
    }

    private void handle(Context ctx) {
        String id = Optional.ofNullable(ctx.queryParam("id")).orElse(ctx.queryParam("userId"));
        CreatePlayerEndPoint.writeResponse(ctx, gson, useCase.execute(id));
    }
}
