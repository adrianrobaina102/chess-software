package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.input.RespondDrawInput;
import software.ulpgc.chess.architecture.operations.draw.RespondDrawOperation;

public class RespondDrawEndPoint implements EndPoint {
    private record RequestBody(String playerId, boolean accept) {}

    private final RespondDrawOperation operation;
    private final Gson gson;

    public RespondDrawEndPoint(RespondDrawOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/matches/{id}/draw/respond", this::handle);
    }

    private void handle(Context ctx) {
        RequestBody body = parseBody(ctx, gson, RequestBody.class);
        if (body == null) return;
        RespondDrawInput input = new RespondDrawInput(ctx.pathParam("id"), body.playerId(), body.accept());
        CreateMatchEndPoint.writeResponse(ctx, gson, operation.execute(input));
    }
}
