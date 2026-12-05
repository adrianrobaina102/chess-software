package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.bot.BotDifficulty;
import software.ulpgc.chess.architecture.usecases.game.PlayBotMoveUseCase;

import java.util.Map;
import java.util.NoSuchElementException;

public class PlayBotMoveEndPoint implements EndPoint {
    private final Gson gson;
    private final Context context;
    private final PlayBotMoveUseCase useCase;

    public PlayBotMoveEndPoint(Gson gson, Context context, PlayBotMoveUseCase useCase) {
        this.gson = gson;
        this.context = context;
        this.useCase = useCase;
    }

    @Override
    public void execute() {
        String id = context.queryParam("id");
        if (id == null || id.isBlank()) {
            sendError(400, "Missing required query parameter: id");
            return;
        }
        BotDifficulty difficulty = parseDifficulty(context.queryParam("difficulty"));
        try {
            context.status(200).contentType("application/json")
                    .result(gson.toJson(useCase.execute(new PlayBotMoveUseCase.Input(id, difficulty))));
        } catch (NoSuchElementException e) {
            sendError(404, e.getMessage());
        } catch (IllegalArgumentException e) {
            sendError(400, e.getMessage());
        }
    }

    private BotDifficulty parseDifficulty(String raw) {
        if (raw == null || raw.isBlank()) return BotDifficulty.MEDIUM;
        return BotDifficulty.valueOf(raw.trim().toUpperCase());
    }

    private void sendError(int status, String message) {
        context.status(status).contentType("application/json").result(gson.toJson(Map.of("error", message)));
    }
}
