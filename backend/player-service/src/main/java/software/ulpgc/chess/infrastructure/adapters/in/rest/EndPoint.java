package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.util.Map;

public interface EndPoint {
    void execute(Javalin app);

    default <T> T parseBody(Context ctx, Gson gson, Class<T> type) {
        try {
            T result = gson.fromJson(ctx.body(), type);
            if (result == null) {
                ctx.status(400).contentType("application/json").result(gson.toJson(Map.of("error", "Empty request body")));
            }
            return result;
        } catch (JsonSyntaxException e) {
            ctx.status(400).contentType("application/json").result(gson.toJson(Map.of("error", "Invalid JSON body")));
            return null;
        }
    }
}
