package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.GetPlayerOperation;

import java.util.Optional;

public class GetPlayerEndPoint implements EndPoint {
    private final GetPlayerOperation operation;
    private final Gson gson;

    public GetPlayerEndPoint(GetPlayerOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/players", ctx -> handle(ctx));
    }

    private void handle(Context ctx) {
        String id = Optional.ofNullable(ctx.queryParam("id")).orElse(ctx.queryParam("userId"));
        CreatePlayerEndPoint.writeResponse(ctx, gson, operation.execute(id));
    }
}
