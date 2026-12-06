package software.ulpgc.chess;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import io.javalin.Javalin;
import software.ulpgc.chess.architecture.domain.GameCodeGenerator;
import software.ulpgc.chess.architecture.ports.GameServiceClient;
import software.ulpgc.chess.architecture.ports.MatchListener;
import software.ulpgc.chess.architecture.ports.MatchStore;
import software.ulpgc.chess.architecture.ports.PlayerServiceClient;
import software.ulpgc.chess.architecture.usecases.CreateMatchUseCase;
import software.ulpgc.chess.architecture.usecases.FinishMatchUseCase;
import software.ulpgc.chess.architecture.usecases.GetMatchHistoryUseCase;
import software.ulpgc.chess.architecture.usecases.GetMatchUseCase;
import software.ulpgc.chess.architecture.usecases.JoinMatchUseCase;
import software.ulpgc.chess.infrastructure.adapters.CreateMatchEndPoint;
import software.ulpgc.chess.infrastructure.adapters.FinishMatchEndPoint;
import software.ulpgc.chess.infrastructure.adapters.GetMatchEndPoint;
import software.ulpgc.chess.infrastructure.adapters.GetMatchHistoryEndPoint;
import software.ulpgc.chess.infrastructure.adapters.HttpGameServiceClient;
import software.ulpgc.chess.infrastructure.adapters.HttpPlayerServiceClient;
import software.ulpgc.chess.infrastructure.adapters.JoinMatchEndPoint;
import software.ulpgc.chess.infrastructure.adapters.MatchWebSocketNotifier;
import software.ulpgc.chess.infrastructure.adapters.SqlMatchStore;
import software.ulpgc.chess.infrastructure.adapters.WebService;
import software.ulpgc.chess.infrastructure.dialect.SqliteDialect;

import java.io.File;
import java.net.http.HttpClient;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Instant;

public class Main {
    public static void main(String[] args) throws SQLException {
        String dbPath = System.getenv().getOrDefault("MATCH_DB_PATH", "db/sqlite/match.db");
        File dbFile = new File(dbPath);
        if (dbFile.getParentFile() != null) {
            dbFile.getParentFile().mkdirs();
        }
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        MatchStore matchStore = new SqlMatchStore(connection, new SqliteDialect());
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(Instant.class, (JsonSerializer<Instant>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
                .registerTypeAdapter(Instant.class, (JsonDeserializer<Instant>) (json, type, ctx) -> Instant.parse(json.getAsString()))
                .create();

        String gameServiceUrl = System.getenv().getOrDefault("GAME_SERVICE_URL", "http://localhost:7070");
        String playerServiceUrl = System.getenv().getOrDefault("PLAYER_SERVICE_URL", "http://localhost:7072");
        GameServiceClient gameServiceClient = new HttpGameServiceClient(HttpClient.newHttpClient(), gson, gameServiceUrl);
        PlayerServiceClient playerServiceClient = new HttpPlayerServiceClient(HttpClient.newHttpClient(), gson, playerServiceUrl);
        MatchWebSocketNotifier wsNotifier = new MatchWebSocketNotifier(gson);
        MatchListener matchListener = match -> {
            matchStore.save(match);
            wsNotifier.onMatchUpdated(match);
            System.out.println("Sala actualizada: " + match.code() + " [" + match.status() + "]");
        };

        CreateMatchUseCase createMatchUseCase = new CreateMatchUseCase(matchStore, gameServiceClient, matchListener);
        JoinMatchUseCase joinMatchUseCase = new JoinMatchUseCase(matchStore, matchListener);
        GetMatchUseCase getMatchUseCase = new GetMatchUseCase(matchStore);
        GetMatchHistoryUseCase getMatchHistoryUseCase = new GetMatchHistoryUseCase(matchStore);
        FinishMatchUseCase finishMatchUseCase = new FinishMatchUseCase(matchStore, matchListener, playerServiceClient);

        String id = args.length > 0 ? args[0] : "ms1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7073;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        new WebService("match_service_v1", id, host, port, consul, app -> {
            new CreateMatchEndPoint(createMatchUseCase, gson).execute(app);
            new JoinMatchEndPoint(gson, joinMatchUseCase).execute(app);
            new GetMatchEndPoint(getMatchUseCase, gson).execute(app);
            new GetMatchHistoryEndPoint(getMatchHistoryUseCase, gson).execute(app);
            new FinishMatchEndPoint(finishMatchUseCase, gson).execute(app);
            app.ws("/ws/matches/{id}", ws -> {
                ws.onConnect(ctx -> {
                    ctx.enableAutomaticPings();
                    wsNotifier.register(ctx.pathParam("id"), ctx);
                });
                ws.onClose(ctx -> wsNotifier.unregister(ctx.pathParam("id"), ctx));
            });
        }).start();

        System.out.println("Match-service iniciado en http://" + host + ":" + port);
        System.out.println(" - Crear sala:     POST http://localhost:7073/api/matches");
        System.out.println(" - Unirse a sala:  POST http://localhost:7073/api/matches/join");
        System.out.println(" - Consultar sala: GET  http://localhost:7073/api/matches/{code}");
        System.out.println(" - Finalizar sala: POST http://localhost:7073/api/matches/finish");
    }
}
