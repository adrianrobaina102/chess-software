package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.input.CreateMatchInput;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.operations.match.CreateMatchOperation;
import software.ulpgc.chess.architecture.operations.Output;

import java.util.Map;

public class CreateMatchEndPoint implements EndPoint{
    private final CreateMatchOperation operation;
    private final Gson gson;

    public CreateMatchEndPoint(CreateMatchOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/matches", this::handle);
    }

    private void handle(Context ctx) {
        CreateMatchInput input = parseBody(ctx, gson, CreateMatchInput.class);
        if (input == null) return;
        writeResponse(ctx, gson, operation.execute(input));
    }

    static <T> void writeResponse(Context ctx, Gson gson, Output<T> output) {
        Object payload = output.isSuccess() ? output.result() : Map.of("error", output.error());
        ctx.status(output.status()).contentType("application/json").result(gson.toJson(payload));
    }
}
