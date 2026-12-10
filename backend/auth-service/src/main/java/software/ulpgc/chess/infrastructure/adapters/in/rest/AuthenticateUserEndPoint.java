package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.operations.AuthenticateUserOperation;

public class AuthenticateUserEndPoint implements EndPoint {
    private final AuthenticateUserOperation operation;
    private final Gson gson;

    public AuthenticateUserEndPoint(AuthenticateUserOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/auth/login", ctx -> handle(ctx));
    }

    private void handle(Context ctx) {
        Credentials credentials = parseBody(ctx, gson, Credentials.class);
        if (credentials == null) return;
        RegisterUserEndPoint.writeResponse(ctx, gson, operation.execute(credentials));
    }
}
