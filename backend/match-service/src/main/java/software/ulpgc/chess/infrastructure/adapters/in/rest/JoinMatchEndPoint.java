package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.input.JoinMatchInput;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.operations.match.JoinMatchOperation;

public class JoinMatchEndPoint implements EndPoint{
    private final Gson gson;
    private final JoinMatchOperation operation;

    public JoinMatchEndPoint(Gson gson, JoinMatchOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/api/matches/join", this::handle);
    }

    private void handle(Context ctx) {
        Match match = parseBody(ctx, gson, Match.class);
        if (match == null) return;
        CreateMatchEndPoint.writeResponse(ctx, gson, operation.execute(
                new JoinMatchInput(match.code(),
                        match.blackPlayerId())));
    }
}
