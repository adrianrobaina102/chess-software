package software.ulpgc.chess;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.chess.architecture.ports.PlayerStore;
import software.ulpgc.chess.architecture.usecases.CreatePlayerUseCase;
import software.ulpgc.chess.architecture.usecases.GetPlayerUseCase;
import software.ulpgc.chess.infrastructure.adapters.CreatePlayerEndPoint;
import software.ulpgc.chess.infrastructure.adapters.GetPlayerEndPoint;
import software.ulpgc.chess.infrastructure.adapters.SqlPlayerStore;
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

        Javalin app = Javalin.create(config ->
                config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()))
        ).start(7072);

        new CreatePlayerEndPoint(createPlayerUseCase, gson).execute(app);
        new GetPlayerEndPoint(getPlayerUseCase, gson).execute(app);

        System.out.println("Player-service iniciado en http://localhost:7072");
        System.out.println(" - Crear jugador:     POST http://localhost:7072/api/players");
        System.out.println(" - Consultar jugador: GET  http://localhost:7072/api/players?id=...");
    }
}
