package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.FinishMatchInput;
import software.ulpgc.chess.architecture.usecases.FinishMatchUseCase;

public class FinishMatchEndPoint implements EndPoint {
    private final FinishMatchUseCase useCase;
    private final Gson gson;

    public FinishMatchEndPoint(FinishMatchUseCase useCase, Gson gson) {
        this.useCase = useCase;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/matches/finish", this::handle);
    }

    private void handle(Context ctx) {
        FinishMatchInput input = parseBody(ctx, gson, FinishMatchInput.class);
        if (input == null) return;
        CreateMatchEndPoint.writeResponse(ctx, gson, useCase.execute(input));
    }
}
