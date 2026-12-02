package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.AuthSession;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.usecases.Output;
import software.ulpgc.chess.architecture.usecases.RegisterUserUseCase;

import java.util.Map;

public class RegisterUserEndPoint implements EndPoint {
    private final RegisterUserUseCase useCase;
    private final Gson gson;

    public RegisterUserEndPoint(RegisterUserUseCase useCase, Gson gson) {
        this.useCase = useCase;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.unsafe.routes.post("/api/register", ctx -> handle(ctx));
    }

    private void handle(Context ctx) {
        Credentials credentials = parseCredentials(ctx, gson);
        if (credentials == null) return;
        writeResponse(ctx, gson, useCase.execute(credentials));
    }

    static Credentials parseCredentials(Context ctx, Gson gson) {
        try {
            Credentials credentials = gson.fromJson(ctx.body(), Credentials.class);
            if (credentials == null) {
                ctx.status(400).contentType("application/json").result(gson.toJson(Map.of("error", "Empty request body")));
            }
            return credentials;
        } catch (JsonSyntaxException e) {
            ctx.status(400).contentType("application/json").result(gson.toJson(Map.of("error", "Invalid JSON body")));
            return null;
        }
    }

    static void writeResponse(Context ctx, Gson gson, Output<AuthSession> output) {
        Object payload = output.isSuccess() ? output.result() : Map.of("error", output.error());
        ctx.status(output.status()).contentType("application/json").result(gson.toJson(payload));
    }
}
