package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.AuthSession;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.operations.RegisterUserOperation;

import java.util.Map;

public class RegisterUserEndPoint implements EndPoint {
    private final RegisterUserOperation operation;
    private final Gson gson;

    public RegisterUserEndPoint(RegisterUserOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/register", this::handle);
    }

    private void handle(Context ctx) {
        Credentials credentials = parseBody(ctx, gson, Credentials.class);
        if (credentials == null) return;
        writeResponse(ctx, gson, operation.execute(credentials));
    }

    static void writeResponse(Context ctx, Gson gson, Output<AuthSession> output) {
        Object payload = output.isSuccess() ? output.result() : Map.of("error", output.error());
        ctx.status(output.status()).contentType("application/json").result(gson.toJson(payload));
    }
}
