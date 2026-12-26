package software.ulpgc.chess.infrastructure.service;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.chess.architecture.operations.CreatePlayerOperation;
import software.ulpgc.chess.architecture.operations.GetPlayerOperation;
import software.ulpgc.chess.architecture.operations.UpdatePlayerStatsOperation;
import software.ulpgc.chess.architecture.ports.out.PlayerStore;
import software.ulpgc.chess.infrastructure.adapters.in.rest.CreatePlayerEndPoint;
import software.ulpgc.chess.infrastructure.adapters.in.rest.GetPlayerEndPoint;
import software.ulpgc.chess.infrastructure.adapters.in.rest.UpdatePlayerStatsEndPoint;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlPlayerStore;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqliteDialect;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PlayerWiring {
    private final Gson gson = new Gson();
    private final CreatePlayerOperation createPlayerOperation;
    private final GetPlayerOperation getPlayerOperation;
    private final UpdatePlayerStatsOperation updatePlayerStatsOperation;

    public PlayerWiring() throws SQLException {
        PlayerStore playerStore = new SqlPlayerStore(openConnection(), new SqliteDialect());
        this.createPlayerOperation = new CreatePlayerOperation(playerStore);
        this.getPlayerOperation = new GetPlayerOperation(playerStore);
        this.updatePlayerStatsOperation = new UpdatePlayerStatsOperation(playerStore);
    }

    public void registerEndpoints(Javalin app) {
        new CreatePlayerEndPoint(createPlayerOperation, gson).execute(app);
        new GetPlayerEndPoint(getPlayerOperation, gson).execute(app);
        new UpdatePlayerStatsEndPoint(gson, updatePlayerStatsOperation).execute(app);
    }

    private Connection openConnection() throws SQLException {
        String dbPath = System.getenv().getOrDefault("PLAYER_DB_PATH", "db/sqlite/player.db");
        File dbFile = new File(dbPath);
        if (dbFile.getParentFile() != null) dbFile.getParentFile().mkdirs();
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (var stmt = conn.createStatement()) {
            stmt.execute("PRAGMA journal_mode=WAL");
            stmt.execute("PRAGMA busy_timeout=5000");
        }
        return conn;
    }
}
