package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.match.GetMatchOperation;

public class GetMatchEndPoint implements EndPoint {
    private final GetMatchOperation operation;
    private final Gson gson;

    public GetMatchEndPoint(GetMatchOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/matches/{code}", this::handle);
    }

    private void handle(Context ctx) {
        String code = ctx.pathParam("code");
        CreateMatchEndPoint.writeResponse(ctx, gson, operation.execute(code));
    }
}
