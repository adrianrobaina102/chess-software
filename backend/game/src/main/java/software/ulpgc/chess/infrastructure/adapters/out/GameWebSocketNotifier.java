package software.ulpgc.chess.infrastructure.adapters.out;

import com.google.gson.Gson;
import io.javalin.websocket.WsContext;
import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.GameStatusEvaluator;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.ports.out.GameListener;
import software.ulpgc.chess.architecture.ports.out.GamePositionSerializer;
import software.ulpgc.chess.architecture.ports.out.PositionSerializer;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class GameWebSocketNotifier implements GameListener {
    private final Gson gson;
    private final Map<String, Set<WsContext>> sessions;
    private final GamePositionSerializer gamePositionSerializer;
    private final GameStatusEvaluator statusEvaluator;
    private final CheckDetector checkDetector;
    private final PositionSerializer positionSerializer;

    public GameWebSocketNotifier(Gson gson, GamePositionSerializer gamePositionSerializer, GameStatusEvaluator statusEvaluator, CheckDetector checkDetector, PositionSerializer positionSerializer) {
        this.gson = gson;
        this.sessions = new ConcurrentHashMap<>();
        this.gamePositionSerializer = gamePositionSerializer;
        this.statusEvaluator = statusEvaluator;
        this.checkDetector = checkDetector;
        this.positionSerializer = positionSerializer;
    }

    @Override
    public void onGameUpdated(String idGame, GamePosition gamePosition) {
        Set<WsContext> wsContexts = sessions.get(idGame);
        if (wsContexts == null) return;
        wsContexts.stream()
                .filter(ctx -> ctx.session.isOpen())
                .forEach(ctx -> ctx.send(json(idGame, gamePosition)));
    }

    private String json(String idGame, GamePosition gamePosition) {
        return gson.toJson(Map.of(
                "idGame", idGame,
                "fen", gamePositionSerializer.serialize(gamePosition),
                "status", statusEvaluator.evaluate(gamePosition).name(),
                "kingSquare", checkDetector.findKingSquare(gamePosition.board(), gamePosition.state().side())
                        .map(positionSerializer::serialize)
                        .orElse("")
        ));
    }
    public void register(String idGame, WsContext ctx) {
        sessions.computeIfAbsent(idGame, k -> ConcurrentHashMap.newKeySet()).add(ctx);
    }
    public void unregister(String idGame, WsContext ctx) {
        Set<WsContext> clients = sessions.get(idGame);
        if (clients != null) clients.remove(ctx);
    }

}
