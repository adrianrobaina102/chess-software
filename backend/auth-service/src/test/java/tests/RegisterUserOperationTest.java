package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.AuthSession;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.out.UserStore;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.operations.RegisterUserOperation;
import software.ulpgc.chess.infrastructure.adapters.out.security.HmacTokenProvider;
import software.ulpgc.chess.infrastructure.adapters.out.security.Sha256PasswordHasher;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

public class RegisterUserOperationTest {

    private UserStore inMemoryStore(Map<String, User> memory) {
        return new UserStore() {
            @Override
            public void save(User user) {
                memory.put(user.username(), user);
            }

            @Override
            public Optional<User> findByUsername(String username) {
                return Optional.ofNullable(memory.get(username));
            }

            @Override
            public void close() {}
        };
    }

    @Test
    @DisplayName("Debe registrar un usuario nuevo, notificar al listener y devolver 201 Created")
    void shouldRegisterNewUser() {
        Map<String, User> memory = new HashMap<>();
        UserStore store = inMemoryStore(memory);
        AtomicReference<User> notified = new AtomicReference<>();
        RegisterUserOperation operation = new RegisterUserOperation(
                store,
                new Sha256PasswordHasher(),
                new HmacTokenProvider("test-secret", 3600_000L),
                user -> {
                    memory.put(user.username(), user);
                    notified.set(user);
                }
        );

        Output<AuthSession> output = operation.execute(new Credentials("adrian", "secret123"));

        assertThat(output.status()).isEqualTo(201);
        assertThat(output.isSuccess()).isTrue();
        assertThat(output.result().username()).isEqualTo("adrian");
        assertThat(output.result().token()).isNotBlank();
        assertThat(notified.get()).isNotNull();
        assertThat(store.findByUsername("adrian")).isPresent();
    }

    @Test
    @DisplayName("Debe devolver 400 Bad Request si faltan credenciales")
    void shouldReturnBadRequestWhenCredentialsMissing() {
        RegisterUserOperation operation = new RegisterUserOperation(
                inMemoryStore(new HashMap<>()),
                new Sha256PasswordHasher(),
                new HmacTokenProvider("test-secret", 3600_000L),
                user -> {}
        );

        assertThat(operation.execute(null).status()).isEqualTo(400);
        assertThat(operation.execute(new Credentials("", "123")).status()).isEqualTo(400);
        assertThat(operation.execute(new Credentials("adrian", " ")).status()).isEqualTo(400);
    }

    @Test
    @DisplayName("Debe devolver 409 Conflict si el username ya existe")
    void shouldReturnConflictWhenUserExists() {
        Map<String, User> memory = new HashMap<>();
        memory.put("adrian", new User("u-1", "adrian", "hash"));
        RegisterUserOperation operation = new RegisterUserOperation(
                inMemoryStore(memory),
                new Sha256PasswordHasher(),
                new HmacTokenProvider("test-secret", 3600_000L),
                user -> {}
        );

        Output<AuthSession> output = operation.execute(new Credentials("adrian", "secret123"));

        assertThat(output.status()).isEqualTo(409);
        assertThat(output.isSuccess()).isFalse();
    }
}
