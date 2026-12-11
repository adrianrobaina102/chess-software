package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.util.Map;

public interface EndPoint {
    void execute(Javalin app);

    default void sendError(Context context, Gson gson, int status, String message) {
        context.status(status)
                .contentType("application/json")
                .result(gson.toJson(Map.of("error", message)));
    }
}
