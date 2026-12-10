package software.ulpgc.chess;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.chess.architecture.ports.PlayerStore;
import software.ulpgc.chess.architecture.operations.CreatePlayerOperation;
import software.ulpgc.chess.architecture.operations.GetPlayerOperation;
import software.ulpgc.chess.architecture.operations.UpdatePlayerStatsOperation;
import software.ulpgc.chess.infrastructure.adapters.in.rest.CreatePlayerEndPoint;
import software.ulpgc.chess.infrastructure.adapters.in.rest.GetPlayerEndPoint;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlPlayerStore;
import software.ulpgc.chess.infrastructure.adapters.in.rest.UpdatePlayerStatsEndPoint;
import software.ulpgc.chess.infrastructure.service.WebService;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqliteDialect;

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

        CreatePlayerOperation createPlayerOperation = new CreatePlayerOperation(playerStore);
        GetPlayerOperation getPlayerOperation = new GetPlayerOperation(playerStore);
        UpdatePlayerStatsOperation updatePlayerStatsOperation = new UpdatePlayerStatsOperation(playerStore);

        String id = args.length > 0 ? args[0] : "ps1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7072;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        new WebService("player_service_v1", id, host, port, consul, app -> {
            new CreatePlayerEndPoint(createPlayerOperation, gson).execute(app);
            new GetPlayerEndPoint(getPlayerOperation, gson).execute(app);
            new UpdatePlayerStatsEndPoint(gson, updatePlayerStatsOperation).execute(app);
        }).start();

        System.out.println("Player-service iniciado en http://" + host + ":" + port);
        System.out.println(" - Crear jugador:     POST http://localhost:7072/api/players");
        System.out.println(" - Consultar jugador: GET  http://localhost:7072/api/players?id=...");
        System.out.println(" - Actualizar stats:  PUT  http://localhost:7072/api/players/stats?id=...&outcome=...");
    }
}
