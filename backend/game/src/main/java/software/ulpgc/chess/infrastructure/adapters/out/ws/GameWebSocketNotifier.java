package software.ulpgc.chess.infrastructure.adapters.out.ws;

import io.javalin.websocket.WsContext;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.ports.out.events.GameObservable;
import software.ulpgc.chess.architecture.ports.out.events.GameObserver;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class GameWebSocketNotifier implements GameObservable {
    private final Map<String, Set<WsContext>> sessions = new ConcurrentHashMap<>();
    private final Map<String, Set<GameObserver>> observers = new ConcurrentHashMap<>();
    private final GameEventPayloadSerializer payloadSerializer;

    public GameWebSocketNotifier(GameEventPayloadSerializer payloadSerializer) {
        this.payloadSerializer = payloadSerializer;
    }

    @Override
    public void notifyObservers(String idGame, GamePosition gamePosition) {
        String payload = payloadSerializer.serialize(idGame, gamePosition);
        Set<WsContext> wsContexts = sessions.get(idGame);
        if (wsContexts != null) {
            wsContexts.stream().filter(ctx -> ctx.session.isOpen()).forEach(ctx -> ctx.send(payload));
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

    public void register(String idGame, WsContext ctx) {
        sessions.computeIfAbsent(idGame, k -> ConcurrentHashMap.newKeySet()).add(ctx);
    }

    public void unregister(String idGame, WsContext ctx) {
        Set<WsContext> clients = sessions.get(idGame);
        if (clients != null) clients.remove(ctx);
    }
}
