package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.bot.BotDifficulty;
import software.ulpgc.chess.architecture.operations.game.PlayBotMoveOperation;

import java.util.NoSuchElementException;

public class PlayBotMoveEndPoint implements EndPoint {
    private final Gson gson;
    private final PlayBotMoveOperation operation;

    public PlayBotMoveEndPoint(Gson gson, PlayBotMoveOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/games/bot-move", this::handle);
    }

    private void handle(Context context) {
        String id = context.queryParam("id");
        if (id == null || id.isBlank()) {
            sendError(context, gson, 400, "Missing required query parameter: id");
            return;
        }
        try {
            BotDifficulty difficulty = parseDifficulty(context.queryParam("difficulty"));
            context.status(200).contentType("application/json")
                    .result(gson.toJson(operation.execute(new PlayBotMoveOperation.Input(id, difficulty))));
        } catch (NoSuchElementException e) {
            sendError(context, gson, 404, e.getMessage());
        } catch (IllegalArgumentException e) {
            sendError(context, gson, 400, e.getMessage());
        }
    }

    private BotDifficulty parseDifficulty(String raw) {
        if (raw == null || raw.isBlank()) return BotDifficulty.MEDIUM;
        return BotDifficulty.valueOf(raw.trim().toUpperCase());
    }
}
