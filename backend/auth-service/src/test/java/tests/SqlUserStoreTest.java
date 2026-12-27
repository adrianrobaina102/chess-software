package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqliteDialect;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlUserStore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class SqlUserStoreTest {

    @Test
    @DisplayName("Debe guardar y recuperar un usuario por username en SQLite en memoria")
    void shouldSaveAndFindUserByUsername() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
             SqlUserStore store = new SqlUserStore(connection, new SqliteDialect())) {
            User user = new User("u-1", "adrian", "hashed-pw");

            store.save(user);
            Optional<User> loaded = store.findByUsername("adrian");

            assertThat(loaded).contains(user);
            assertThat(store.findByUsername("desconocido")).isEmpty();
            assertThatThrownBy(() -> store.save(user)).isInstanceOf(RuntimeException.class);
        }
    }
}
