package software.ulpgc.chess.infrastructure.service;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.chess.architecture.operations.AuthenticateUserOperation;
import software.ulpgc.chess.architecture.operations.RegisterUserOperation;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.TokenProvider;
import software.ulpgc.chess.architecture.ports.out.UserRegisteredListener;
import software.ulpgc.chess.architecture.ports.out.UserStore;
import software.ulpgc.chess.infrastructure.adapters.in.rest.AuthenticateUserEndPoint;
import software.ulpgc.chess.infrastructure.adapters.in.rest.RegisterUserEndPoint;
import software.ulpgc.chess.infrastructure.adapters.out.http.HttpPlayerNotifier;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlUserStore;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqliteDialect;
import software.ulpgc.chess.infrastructure.adapters.out.security.HmacTokenProvider;
import software.ulpgc.chess.infrastructure.adapters.out.security.Sha256PasswordHasher;

import java.io.File;
import java.net.http.HttpClient;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class AuthWiring {
    private final Gson gson = new Gson();
    private final RegisterUserOperation registerOperation;
    private final AuthenticateUserOperation authenticateOperation;

    public AuthWiring() throws SQLException {
        UserStore userStore = new SqlUserStore(openConnection(), new SqliteDialect());
        PasswordHasher passwordHasher = new Sha256PasswordHasher();
        TokenProvider tokenProvider = new HmacTokenProvider("chess-auth-secret", 3_600_000L);
        String playerUrl = System.getenv().getOrDefault("PLAYER_SERVICE_URL", "http://localhost:7072");
        UserRegisteredListener playerNotifier = new HttpPlayerNotifier(HttpClient.newHttpClient(), gson, playerUrl);
        UserRegisteredListener onRegistered = createListener(userStore, playerNotifier);
        this.registerOperation = new RegisterUserOperation(userStore, passwordHasher, tokenProvider, onRegistered);
        this.authenticateOperation = new AuthenticateUserOperation(userStore, passwordHasher, tokenProvider);
    }

    public void registerEndpoints(Javalin app) {
        new RegisterUserEndPoint(registerOperation, gson).execute(app);
        new AuthenticateUserEndPoint(authenticateOperation, gson).execute(app);
    }

    private Connection openConnection() throws SQLException {
        String dbPath = System.getenv().getOrDefault("AUTH_DB_PATH", "db/sqlite/auth.db");
        File dbFile = new File(dbPath);
        if (dbFile.getParentFile() != null) dbFile.getParentFile().mkdirs();
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (var stmt = conn.createStatement()) {
            stmt.execute("PRAGMA journal_mode=WAL");
            stmt.execute("PRAGMA busy_timeout=5000");
        }
        return conn;
    }

    private UserRegisteredListener createListener(UserStore store, UserRegisteredListener notifier) {
        return user -> {
            try { store.save(user); } catch (SQLException e) { throw new RuntimeException(e); }
            notifier.onUserRegistered(user);
            System.out.println("Usuario registrado: " + user.username());
        };
    }
}
