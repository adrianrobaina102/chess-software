package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;
import software.ulpgc.chess.architecture.model.MatchOutcome;
import software.ulpgc.chess.architecture.model.UpdateStatsInput;
import software.ulpgc.chess.architecture.usecases.UpdatePlayerStatsUseCase;

import java.util.Optional;

public class UpdatePlayerStatsEndPoint implements  EndPoint {
    private final Gson gson;
    private final UpdatePlayerStatsUseCase useCase;

    public UpdatePlayerStatsEndPoint(Gson gson, UpdatePlayerStatsUseCase useCase) {
        this.gson = gson;
        this.useCase = useCase;
    }

    @Override
    public void execute(Javalin app) {
        app.put("/api/players/stats", this::handle);
    }

    private void handle(Context ctx) {
        String id = Optional.ofNullable(ctx.queryParam("id")).orElse(ctx.queryParam("userId"));
        String outcome = ctx.queryParam("outcome");
        CreatePlayerEndPoint.writeResponse(ctx, gson, useCase.execute(new UpdateStatsInput(id, MatchOutcome.valueOf(outcome))));
    }
}
