package software.ulpgc.chess;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.chess.architecture.domain.GameCodeGenerator;
import software.ulpgc.chess.architecture.ports.GameServiceClient;
import software.ulpgc.chess.architecture.ports.MatchListener;
import software.ulpgc.chess.architecture.ports.MatchStore;
import software.ulpgc.chess.architecture.usecases.CreateMatchUseCase;
import software.ulpgc.chess.architecture.usecases.GetMatchUseCase;
import software.ulpgc.chess.architecture.usecases.JoinMatchUseCase;
import software.ulpgc.chess.infrastructure.adapters.CreateMatchEndPoint;
import software.ulpgc.chess.infrastructure.adapters.GetMatchEndPoint;
import software.ulpgc.chess.infrastructure.adapters.HttpGameServiceClient;
import software.ulpgc.chess.infrastructure.adapters.JoinMatchEndPoint;
import software.ulpgc.chess.infrastructure.adapters.SqlMatchStore;
import software.ulpgc.chess.infrastructure.dialect.SqliteDialect;

import java.io.File;
import java.net.http.HttpClient;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        String dbPath = System.getenv().getOrDefault("MATCH_DB_PATH", "db/sqlite/match.db");
        File dbFile = new File(dbPath);
        if (dbFile.getParentFile() != null) {
            dbFile.getParentFile().mkdirs();
        }
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        MatchStore matchStore = new SqlMatchStore(connection, new SqliteDialect());
        Gson gson = new Gson();

        String gameServiceUrl = System.getenv().getOrDefault("GAME_SERVICE_URL", "http://localhost:7070");
        GameServiceClient gameServiceClient = new HttpGameServiceClient(HttpClient.newHttpClient(), gson, gameServiceUrl);
        MatchListener matchListener = match -> {
            matchStore.save(match);
            System.out.println("Sala actualizada: " + match.code() + " [" + match.status() + "]");
        };

        CreateMatchUseCase createMatchUseCase = new CreateMatchUseCase(matchStore, gameServiceClient, matchListener);
        JoinMatchUseCase joinMatchUseCase = new JoinMatchUseCase(matchStore, matchListener);
        GetMatchUseCase getMatchUseCase = new GetMatchUseCase(matchStore);

        Javalin app = Javalin.create(config ->
                config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()))
        ).start(7073);

        new CreateMatchEndPoint(createMatchUseCase, gson).execute(app);
        new JoinMatchEndPoint(gson, joinMatchUseCase).execute(app);
        new GetMatchEndPoint(getMatchUseCase, gson).execute(app);

        System.out.println("Match-service iniciado en http://localhost:7073");
        System.out.println(" - Crear sala:     POST http://localhost:7073/api/matches");
        System.out.println(" - Unirse a sala:  POST http://localhost:7073/api/matches/join");
        System.out.println(" - Consultar sala: GET  http://localhost:7073/api/matches?id=...");
    }
}
