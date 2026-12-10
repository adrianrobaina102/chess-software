package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlMatchStore;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqliteDialect;

import java.sql.Connection;
import java.sql.DriverManager;

import static org.assertj.core.api.Assertions.assertThat;

public class SqlMatchStoreTest {

    @Test
    @DisplayName("Debe guardar, actualizar al unirse el jugador negro y buscar por idMatch y code")
    void shouldSaveUpdateAndFindMatch() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
             SqlMatchStore store = new SqlMatchStore(connection, new SqliteDialect())) {
            Match waiting = new Match("m-1", "ABC123", "g-1", "p-white", null, MatchStatus.WAITING);
            store.save(waiting);

            assertThat(store.findById("m-1")).contains(waiting);
            assertThat(store.findByCode("ABC123")).contains(waiting);
            assertThat(store.findByCode("NOPE")).isEmpty();

            Match playing = new Match("m-1", "ABC123", "g-1", "p-white", "p-black", MatchStatus.PLAYING);
            store.save(playing);

            assertThat(store.findById("m-1")).contains(playing);
            assertThat(store.findByCode("ABC123")).contains(playing);

            Match offered = playing.withDrawOfferedBy("p-white");
            store.save(offered);
            assertThat(store.findById("m-1")).contains(offered);
            assertThat(store.findByCode("ABC123")).contains(offered);
        }
    }
}
