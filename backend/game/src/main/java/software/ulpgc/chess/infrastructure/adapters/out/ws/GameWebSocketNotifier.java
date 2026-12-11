package software.ulpgc.chess.infrastructure.adapters.out.ws;

import com.google.gson.Gson;
import io.javalin.websocket.WsContext;
import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.GameStatusEvaluator;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.ports.out.events.GameObservable;
import software.ulpgc.chess.architecture.ports.out.events.GameObserver;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;
import software.ulpgc.chess.architecture.ports.out.serializers.PositionSerializer;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class GameWebSocketNotifier implements GameObservable {
    private final Gson gson;
    private final Map<String, Set<WsContext>> sessions;
    private final GamePositionSerializer gamePositionSerializer;
    private final GameStatusEvaluator statusEvaluator;
    private final CheckDetector checkDetector;
    private final PositionSerializer positionSerializer;
    private Map<String, Set<GameObserver>> observers;

    public GameWebSocketNotifier(Gson gson, GamePositionSerializer gamePositionSerializer, GameStatusEvaluator statusEvaluator, CheckDetector checkDetector, PositionSerializer positionSerializer) {
        this.gson = gson;
        this.sessions = new ConcurrentHashMap<>();
        this.gamePositionSerializer = gamePositionSerializer;
        this.statusEvaluator = statusEvaluator;
        this.checkDetector = checkDetector;
        this.positionSerializer = positionSerializer;
        this.observers = new ConcurrentHashMap<>();
    }

    @Override
    public void notifyObservers(String idGame, GamePosition gamePosition) {
        String payload = json(idGame, gamePosition);
        Set<WsContext> wsContexts = sessions.get(idGame);
        if (wsContexts != null) {
            wsContexts.stream()
                    .filter(ctx -> ctx.session.isOpen())
                    .forEach(ctx -> ctx.send(payload));
        }
        Set<GameObserver> gameObservers = observers.get(idGame);
        if (gameObservers != null) {
            gameObservers.forEach(observer -> observer.onGameUpdate(idGame, payload));
        }
    }

    @Override
    public void addObserver(String idGame, GameObserver observer) {
        observers.computeIfAbsent(idGame, k -> ConcurrentHashMap.newKeySet()).add(observer);
    }

    @Override
    public void removeObserver(String idGame, GameObserver observer) {
        Set<GameObserver> set = observers.get(idGame);
        if (set != null) set.remove(observer);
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
