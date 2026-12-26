package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.game.GetFamousGamesOperation;

public class GetFamousGamesEndPoint implements EndPoint {
    private final GetFamousGamesOperation operation;
    private final Gson gson;

    public GetFamousGamesEndPoint(GetFamousGamesOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/api/games/famous", this::handle);
    }

    private void handle(Context context) {
        context.status(200)
                .contentType("application/json")
                .result(gson.toJson(operation.execute(null)));
    }
}
