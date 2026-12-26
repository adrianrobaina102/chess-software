package software.ulpgc.chess.infrastructure.service;

import io.javalin.Javalin;
import software.ulpgc.chess.infrastructure.adapters.in.rest.*;

public class GameEndpoints {
    private final GameWiring wiring;

    public GameEndpoints(GameWiring wiring) {
        this.wiring = wiring;
    }

    public void register(Javalin app) {
        var gson = wiring.adapters.gson;
        new GetInitialBoardEndPoint(wiring.getInitialBoard).execute(app);
        new MovePieceEndPoint(wiring.movePiece).execute(app);
        new GetAvailableMovesEndPoint(wiring.getAvailableMoves, gson).execute(app);
        new GetGameStatusEndPoint(gson, wiring.getGameStatus).execute(app);
        new CreateGameEndPoint(gson, wiring.createGame).execute(app);
        new GetFamousGamesEndPoint(wiring.getFamousGames, gson).execute(app);
        new GetGameEndPoint(gson, wiring.getGame).execute(app);
        new PlayBotMoveEndPoint(gson, wiring.playBotMove).execute(app);
        new UpdateGameEndPoint(gson, wiring.playMove).execute(app);
        app.ws("/ws/games/{id}", ws -> {
            ws.onConnect(ctx -> {
                ctx.enableAutomaticPings();
                wiring.adapters.wsNotifier.register(ctx.pathParam("id"), ctx);
            });
            ws.onClose(ctx -> wiring.adapters.wsNotifier.unregister(ctx.pathParam("id"), ctx));
        });
    }
}
