package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Stats;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlPlayerStore;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqliteDialect;

import java.sql.Connection;
import java.sql.DriverManager;

import static org.assertj.core.api.Assertions.assertThat;

public class SqlPlayerStoreTest {

    @Test
    @DisplayName("Debe guardar y consultar un jugador por idPlayer e idUser en SQLite en memoria")
    void shouldSaveAndFindPlayer() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
             SqlPlayerStore store = new SqlPlayerStore(connection, new SqliteDialect())) {
            Player player = new Player("p-1", "u-1", "adrian", new Stats(1, 0, 2));

            store.save(player);

            assertThat(store.findById("p-1")).contains(player);
            assertThat(store.findByUserId("u-1")).contains(player);
            assertThat(store.findById("missing")).isEmpty();
        }
    }
}
