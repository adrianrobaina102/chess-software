package tests.out;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqliteDialect;
import software.ulpgc.chess.infrastructure.adapters.in.deserializers.FenBoardDeserializer;
import software.ulpgc.chess.infrastructure.adapters.in.deserializers.FenGamePositionDeserializer;
import software.ulpgc.chess.infrastructure.adapters.in.deserializers.FenStateDeserializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenBoardSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenGamePositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenStateSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlGameStore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.chess.architecture.model.board.Square.at;

public class SqlGameStoreTest {

    @Test
    @DisplayName("Debe guardar, actualizar posiciones y registrar el historial ordenado de jugadas en SQLite")
    void shouldSaveLoadAndAppendMovesInOrder() throws Exception {
        var serializer = new FenGamePositionSerializer(new FenBoardSerializer(), new FenStateSerializer());
        var deserializer = new FenGamePositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer());

        try (Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
             SqlGameStore store = new SqlGameStore(connection, new SqliteDialect(), serializer, deserializer)) {

            assertThat(store.load("missing")).isEmpty();
            assertThat(store.loadMoves("missing")).isEmpty();

            GamePosition initial = GamePosition.initial();
            store.save("g-1", initial);
            Optional<GamePosition> loaded = store.load("g-1");
            assertThat(loaded).isPresent();
            assertThat(serializer.serialize(loaded.get())).isEqualTo(serializer.serialize(initial));

            GamePosition afterE4 = initial.move(new Move(at("e2"), at("e4")));
            store.save("g-1", afterE4);
            store.appendMove("g-1", "e2e4");

            GamePosition afterE5 = afterE4.move(new Move(at("e7"), at("e5")));
            store.save("g-1", afterE5);
            store.appendMove("g-1", "e7e5");

            assertThat(serializer.serialize(store.load("g-1").orElseThrow()))
                    .isEqualTo(serializer.serialize(afterE5));
            assertThat(store.loadMoves("g-1")).containsExactly("e2e4", "e7e5");
        }
    }
}
