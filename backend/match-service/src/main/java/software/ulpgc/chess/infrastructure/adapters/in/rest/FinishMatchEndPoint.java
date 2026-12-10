package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.input.FinishMatchInput;
import software.ulpgc.chess.architecture.operations.match.FinishMatchOperation;

public class FinishMatchEndPoint implements EndPoint {
    private final FinishMatchOperation operation;
    private final Gson gson;

    public FinishMatchEndPoint(FinishMatchOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/matches/finish", this::handle);
    }

    private void handle(Context ctx) {
        FinishMatchInput input = parseBody(ctx, gson, FinishMatchInput.class);
        if (input == null) return;
        CreateMatchEndPoint.writeResponse(ctx, gson, operation.execute(input));
    }
}
