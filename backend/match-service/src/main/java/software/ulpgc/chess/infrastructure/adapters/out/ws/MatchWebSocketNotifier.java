package software.ulpgc.chess.infrastructure.adapters.out.ws;

import com.google.gson.Gson;
import io.javalin.websocket.WsContext;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.out.MatchListener;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class MatchWebSocketNotifier implements MatchListener {
    private final Gson gson;
    private final Map<String, Set<WsContext>> sessions = new ConcurrentHashMap<>();

    public MatchWebSocketNotifier(Gson gson) {
        this.gson = gson;
    }

    @Override
    public void onMatchUpdated(Match match) {
        Set<WsContext> clients = sessions.get(match.idMatch());
        if (clients == null) return;
        String payload = gson.toJson(match);
        clients.stream()
                .filter(ctx -> ctx.session.isOpen())
                .forEach(ctx -> ctx.send(payload));
    }

    public void register(String idMatch, WsContext ctx) {
        sessions.computeIfAbsent(idMatch, k -> ConcurrentHashMap.newKeySet()).add(ctx);
    }

    public void unregister(String idMatch, WsContext ctx) {
        Set<WsContext> clients = sessions.get(idMatch);
        if (clients != null) clients.remove(ctx);
    }
}
