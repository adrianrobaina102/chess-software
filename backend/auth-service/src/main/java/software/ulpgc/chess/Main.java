package software.ulpgc.chess;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.chess.architecture.ports.PasswordHasher;
import software.ulpgc.chess.architecture.ports.TokenProvider;
import software.ulpgc.chess.architecture.ports.UserRegisteredListener;
import software.ulpgc.chess.architecture.ports.UserStore;
import software.ulpgc.chess.architecture.usecases.AuthenticateUserUseCase;
import software.ulpgc.chess.architecture.usecases.RegisterUserUseCase;
import software.ulpgc.chess.infrastructure.Dialect.SqliteDialect;
import software.ulpgc.chess.infrastructure.adapters.AuthenticateUserEndPoint;
import software.ulpgc.chess.infrastructure.adapters.HmacTokenProvider;
import software.ulpgc.chess.infrastructure.adapters.HttpPlayerNotifier;
import software.ulpgc.chess.infrastructure.adapters.RegisterUserEndPoint;
import software.ulpgc.chess.infrastructure.adapters.Sha256PasswordHasher;
import software.ulpgc.chess.infrastructure.adapters.SqlUserStore;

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

        RegisterUserUseCase registerUseCase = new RegisterUserUseCase(
                userStore, passwordHasher, tokenProvider, onUserRegistered
        );
        AuthenticateUserUseCase authenticateUseCase = new AuthenticateUserUseCase(
                userStore, passwordHasher, tokenProvider
        );

        Javalin app = Javalin.create(config ->
                config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()))
        ).start(7071);
        new RegisterUserEndPoint(registerUseCase, gson).execute(app);
        new AuthenticateUserEndPoint(authenticateUseCase, gson).execute(app);

        System.out.println("Auth-service iniciado en http://localhost:7071");
        System.out.println(" - Registro: POST http://localhost:7071/api/register");
        System.out.println(" - Login:    POST http://localhost:7071/api/auth/login");
    }
}
