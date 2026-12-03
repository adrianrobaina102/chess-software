package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.JoinMatchInput;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.usecases.JoinMatchUseCase;

public class JoinMatchEndPoint implements EndPoint{
    private final Gson gson;
    private final JoinMatchUseCase useCase;

    public JoinMatchEndPoint(Gson gson, JoinMatchUseCase useCase) {
        this.gson = gson;
        this.useCase = useCase;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/matches/join", this::handle);
    }

    private void handle(Context ctx) {
        Match match = CreateMatchEndPoint.parseMatch(ctx, gson);
        if (match == null) return;
        CreateMatchEndPoint.writeResponse(ctx, gson, useCase.execute(
                new JoinMatchInput(match.code(),
                        match.blackPlayerId())));
    }
}
