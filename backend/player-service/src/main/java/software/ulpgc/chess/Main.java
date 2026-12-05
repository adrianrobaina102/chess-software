package software.ulpgc.chess;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.chess.architecture.ports.PlayerStore;
import software.ulpgc.chess.architecture.usecases.CreatePlayerUseCase;
import software.ulpgc.chess.architecture.usecases.GetPlayerUseCase;
import software.ulpgc.chess.architecture.usecases.UpdatePlayerStatsUseCase;
import software.ulpgc.chess.infrastructure.adapters.CreatePlayerEndPoint;
import software.ulpgc.chess.infrastructure.adapters.GetPlayerEndPoint;
import software.ulpgc.chess.infrastructure.adapters.SqlPlayerStore;
import software.ulpgc.chess.infrastructure.adapters.UpdatePlayerStatsEndPoint;
import software.ulpgc.chess.infrastructure.adapters.WebService;
import software.ulpgc.chess.infrastructure.dialect.SqliteDialect;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        String dbPath = System.getenv().getOrDefault("PLAYER_DB_PATH", "db/sqlite/player.db");
        File dbFile = new File(dbPath);
        if (dbFile.getParentFile() != null) {
            dbFile.getParentFile().mkdirs();
        }
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        PlayerStore playerStore = new SqlPlayerStore(connection, new SqliteDialect());
        Gson gson = new Gson();

        CreatePlayerUseCase createPlayerUseCase = new CreatePlayerUseCase(playerStore);
        GetPlayerUseCase getPlayerUseCase = new GetPlayerUseCase(playerStore);
        UpdatePlayerStatsUseCase updatePlayerStatsUseCase = new UpdatePlayerStatsUseCase(playerStore);

        String id = args.length > 0 ? args[0] : "ps1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7072;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        new WebService("player_service_v1", id, host, port, consul, app -> {
            new CreatePlayerEndPoint(createPlayerUseCase, gson).execute(app);
            new GetPlayerEndPoint(getPlayerUseCase, gson).execute(app);
            new UpdatePlayerStatsEndPoint(gson, updatePlayerStatsUseCase).execute(app);
        }).start();

        System.out.println("Player-service iniciado en http://" + host + ":" + port);
        System.out.println(" - Crear jugador:     POST http://localhost:7072/api/players");
        System.out.println(" - Consultar jugador: GET  http://localhost:7072/api/players?id=...");
        System.out.println(" - Actualizar stats:  PUT  http://localhost:7072/api/players/stats?id=...&outcome=...");
    }
}
