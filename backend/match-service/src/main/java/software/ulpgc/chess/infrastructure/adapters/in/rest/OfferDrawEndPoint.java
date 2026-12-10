package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.input.OfferDrawInput;
import software.ulpgc.chess.architecture.operations.draw.OfferDrawOperation;

public class OfferDrawEndPoint implements EndPoint {
    private record RequestBody(String playerId) {}

    private final OfferDrawOperation operation;
    private final Gson gson;

    public OfferDrawEndPoint(OfferDrawOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/matches/{id}/draw/offer", this::handle);
    }

    private void handle(Context ctx) {
        RequestBody body = parseBody(ctx, gson, RequestBody.class);
        if (body == null) return;
        OfferDrawInput input = new OfferDrawInput(ctx.pathParam("id"), body.playerId());
        CreateMatchEndPoint.writeResponse(ctx, gson, operation.execute(input));
    }
}
