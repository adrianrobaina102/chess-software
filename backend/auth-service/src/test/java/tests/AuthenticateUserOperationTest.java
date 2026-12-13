package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.AuthSession;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.UserStore;
import software.ulpgc.chess.architecture.operations.AuthenticateUserOperation;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.infrastructure.adapters.out.security.HmacTokenProvider;
import software.ulpgc.chess.infrastructure.adapters.out.security.Sha256PasswordHasher;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class AuthenticateUserOperationTest {

    @Test
    @DisplayName("Debe autenticar credenciales válidas y devolver 200 OK con token")
    void shouldAuthenticateValidUser() {
        PasswordHasher hasher = new Sha256PasswordHasher();
        Map<String, User> memory = new HashMap<>();
        memory.put("adrian", new User("u-1", "adrian", hasher.hash("secret123")));
        UserStore store = new UserStore() {
            @Override public void save(User user) { memory.put(user.username(), user); }
            @Override public Optional<User> findByUsername(String username) { return Optional.ofNullable(memory.get(username)); }
            @Override public void close() {}
        };
        AuthenticateUserOperation operation = new AuthenticateUserOperation(
                store, hasher, new HmacTokenProvider("test-secret", 3600_000L)
        );

        Output<AuthSession> output = operation.execute(new Credentials("adrian", "secret123"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(output.isSuccess()).isTrue();
        assertThat(output.result().username()).isEqualTo("adrian");
        assertThat(output.result().token()).isNotBlank();
    }

    @Test
    @DisplayName("Debe devolver 401 Unauthorized si el usuario no existe o la contraseña falla")
    void shouldReturnUnauthorizedOnInvalidCredentials() {
        PasswordHasher hasher = new Sha256PasswordHasher();
        Map<String, User> memory = new HashMap<>();
        memory.put("adrian", new User("u-1", "adrian", hasher.hash("secret123")));
        UserStore store = new UserStore() {
            @Override public void save(User user) {}
            @Override public Optional<User> findByUsername(String username) { return Optional.ofNullable(memory.get(username)); }
            @Override public void close() {}
        };
        AuthenticateUserOperation operation = new AuthenticateUserOperation(
                store, hasher, new HmacTokenProvider("test-secret", 3600_000L)
        );

        assertThat(operation.execute(new Credentials("adrian", "wrong")).status()).isEqualTo(401);
        assertThat(operation.execute(new Credentials("otro", "secret123")).status()).isEqualTo(401);
    }

    @Test
    @DisplayName("Debe devolver 400 Bad Request si faltan credenciales")
    void shouldReturnBadRequestOnMissingCredentials() {
        UserStore emptyStore = new UserStore() {
            @Override public void save(User user) {}
            @Override public Optional<User> findByUsername(String username) { return Optional.empty(); }
            @Override public void close() {}
        };
        AuthenticateUserOperation operation = new AuthenticateUserOperation(
                emptyStore, new Sha256PasswordHasher(), new HmacTokenProvider("test-secret", 3600_000L)
        );

        assertThat(operation.execute(null).status()).isEqualTo(400);
        assertThat(operation.execute(new Credentials("adrian", "")).status()).isEqualTo(400);
    }
}
