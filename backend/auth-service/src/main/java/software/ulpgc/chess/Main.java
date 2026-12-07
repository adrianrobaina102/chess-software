package software.ulpgc.chess;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.chess.architecture.ports.PasswordHasher;
import software.ulpgc.chess.architecture.ports.TokenProvider;
import software.ulpgc.chess.architecture.ports.UserRegisteredListener;
import software.ulpgc.chess.architecture.ports.UserStore;
import software.ulpgc.chess.architecture.operations.AuthenticateUserOperation;
import software.ulpgc.chess.architecture.operations.RegisterUserOperation;
import software.ulpgc.chess.infrastructure.Dialect.SqliteDialect;
import software.ulpgc.chess.infrastructure.adapters.AuthenticateUserEndPoint;
import software.ulpgc.chess.infrastructure.adapters.HmacTokenProvider;
import software.ulpgc.chess.infrastructure.adapters.HttpPlayerNotifier;
import software.ulpgc.chess.infrastructure.adapters.RegisterUserEndPoint;
import software.ulpgc.chess.infrastructure.adapters.Sha256PasswordHasher;
import software.ulpgc.chess.infrastructure.adapters.SqlUserStore;
import software.ulpgc.chess.infrastructure.adapters.WebService;

import java.io.File;
import java.net.http.HttpClient;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        String dbPath = System.getenv().getOrDefault("AUTH_DB_PATH", "db/sqlite/auth.db");
        File dbFile = new File(dbPath);
        if (dbFile.getParentFile() != null) {
            dbFile.getParentFile().mkdirs();
        }
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        UserStore userStore = new SqlUserStore(connection, new SqliteDialect());
        PasswordHasher passwordHasher = new Sha256PasswordHasher();
        TokenProvider tokenProvider = new HmacTokenProvider("chess-auth-secret", 3_600_000L);
        Gson gson = new Gson();

        String playerServiceUrl = System.getenv().getOrDefault("PLAYER_SERVICE_URL", "http://localhost:7072");
        UserRegisteredListener playerNotifier = new HttpPlayerNotifier(HttpClient.newHttpClient(), gson, playerServiceUrl);

        UserRegisteredListener onUserRegistered = user -> {
            try {
                userStore.save(user);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            playerNotifier.onUserRegistered(user);
            System.out.println("Usuario registrado: " + user.username());
        };

        RegisterUserOperation registerOperation = new RegisterUserOperation(
                userStore, passwordHasher, tokenProvider, onUserRegistered
        );
        AuthenticateUserOperation authenticateOperation = new AuthenticateUserOperation(
                userStore, passwordHasher, tokenProvider
        );

        String id = args.length > 0 ? args[0] : "as1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7071;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        new WebService("auth_service_v1", id, host, port, consul, app -> {
            new RegisterUserEndPoint(registerOperation, gson).execute(app);
            new AuthenticateUserEndPoint(authenticateOperation, gson).execute(app);
        }).start();

        System.out.println("Auth-service iniciado en http://" + host + ":" + port);
        System.out.println(" - Registro: POST http://localhost:7071/api/register");
        System.out.println(" - Login:    POST http://localhost:7071/api/auth/login");
    }
}
