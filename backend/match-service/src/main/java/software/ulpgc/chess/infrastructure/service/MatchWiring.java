package software.ulpgc.chess.infrastructure.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import software.ulpgc.chess.architecture.operations.clock.TickMatchClockOperation;
import software.ulpgc.chess.architecture.operations.draw.OfferDrawOperation;
import software.ulpgc.chess.architecture.operations.draw.RespondDrawOperation;
import software.ulpgc.chess.architecture.operations.match.*;
import software.ulpgc.chess.architecture.ports.out.GameServiceClient;
import software.ulpgc.chess.architecture.ports.out.MatchListener;
import software.ulpgc.chess.architecture.ports.out.MatchStore;
import software.ulpgc.chess.architecture.ports.out.PlayerServiceClient;
import software.ulpgc.chess.infrastructure.adapters.out.http.HttpGameServiceClient;
import software.ulpgc.chess.infrastructure.adapters.out.http.HttpPlayerServiceClient;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlMatchStore;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqliteDialect;
import software.ulpgc.chess.infrastructure.adapters.out.ws.MatchWebSocketNotifier;

import java.io.File;
import java.net.http.HttpClient;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Instant;

public class MatchWiring {
    public final Gson gson = createGson();
    public final MatchWebSocketNotifier wsNotifier = new MatchWebSocketNotifier(gson);
    public final CreateMatchOperation createMatch;
    public final JoinMatchOperation joinMatch;
    public final GetMatchOperation getMatch;
    public final GetMatchHistoryOperation getMatchHistory;
    public final FinishMatchOperation finishMatch;
    public final TickMatchClockOperation tickClock;
    public final OfferDrawOperation offerDraw;
    public final RespondDrawOperation respondDraw;

    public MatchWiring() throws SQLException {
        MatchStore store = new SqlMatchStore(openConnection(), new SqliteDialect());
        GameServiceClient gameClient = new HttpGameServiceClient(HttpClient.newHttpClient(), gson, env("GAME_SERVICE_URL", "http://localhost:7070"));
        PlayerServiceClient playerClient = new HttpPlayerServiceClient(HttpClient.newHttpClient(), gson, env("PLAYER_SERVICE_URL", "http://localhost:7072"));
        MatchListener listener = match -> {
            store.save(match);
            wsNotifier.onMatchUpdated(match);
            System.out.println("Sala actualizada: " + match.code() + " [" + match.status() + "]");
        };
        this.createMatch = new CreateMatchOperation(store, gameClient, listener);
        this.joinMatch = new JoinMatchOperation(store, listener);
        this.getMatch = new GetMatchOperation(store);
        this.getMatchHistory = new GetMatchHistoryOperation(store);
        this.finishMatch = new FinishMatchOperation(store, listener, playerClient);
        this.tickClock = new TickMatchClockOperation(store, listener);
        this.offerDraw = new OfferDrawOperation(store, listener);
        this.respondDraw = new RespondDrawOperation(store, listener, finishMatch);
    }

    private static Gson createGson() {
        return new GsonBuilder()
                .registerTypeAdapter(Instant.class, (JsonSerializer<Instant>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
                .registerTypeAdapter(Instant.class, (JsonDeserializer<Instant>) (json, type, ctx) -> Instant.parse(json.getAsString()))
                .create();
    }

    private static Connection openConnection() throws SQLException {
        String dbPath = env("MATCH_DB_PATH", "db/sqlite/match.db");
        File dbFile = new File(dbPath);
        if (dbFile.getParentFile() != null) dbFile.getParentFile().mkdirs();
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (var stmt = conn.createStatement()) {
            stmt.execute("PRAGMA journal_mode=WAL");
            stmt.execute("PRAGMA busy_timeout=5000");
        }
        return conn;
    }

    private static String env(String key, String fallback) {
        return System.getenv().getOrDefault(key, fallback);
    }
}
