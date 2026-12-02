package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.usecases.AuthenticateUserUseCase;

public class AuthenticateUserEndPoint implements EndPoint {
    private final AuthenticateUserUseCase useCase;
    private final Gson gson;

    public AuthenticateUserEndPoint(AuthenticateUserUseCase useCase, Gson gson) {
        this.useCase = useCase;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.unsafe.routes.post("/api/auth/login", ctx -> handle(ctx));
    }

    private void handle(Context ctx) {
        Credentials credentials = RegisterUserEndPoint.parseCredentials(ctx, gson);
        if (credentials == null) return;
        RegisterUserEndPoint.writeResponse(ctx, gson, useCase.execute(credentials));
    }
}
