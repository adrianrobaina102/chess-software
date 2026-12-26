package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.input.CreatePlayerInput;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Stats;
import software.ulpgc.chess.architecture.ports.out.PlayerStore;
import software.ulpgc.chess.architecture.operations.CreatePlayerOperation;
import software.ulpgc.chess.architecture.operations.Output;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class CreatePlayerOperationTest {

    private PlayerStore inMemoryStore(Map<String, Player> byId) {
        return new PlayerStore() {
            @Override
            public void save(Player player) {
                byId.put(player.idPlayer(), player);
            }

            @Override
            public Optional<Player> findById(String idPlayer) {
                return Optional.ofNullable(byId.get(idPlayer));
            }

            @Override
            public Optional<Player> findByUserId(String idUser) {
                return byId.values().stream()
                        .filter(p -> p.idUser().equals(idUser))
                        .findFirst();
            }

            @Override
            public void close() {}
        };
    }

    @Test
    @DisplayName("Debe crear un jugador nuevo con 0/0/0 y devolver 201 Created")
    void shouldCreateNewPlayer() {
        Map<String, Player> memory = new HashMap<>();
        PlayerStore store = inMemoryStore(memory);
        CreatePlayerOperation operation = new CreatePlayerOperation(store);

        Output<Player> output = operation.execute(new CreatePlayerInput("u-1", "adrian"));

        assertThat(output.status()).isEqualTo(201);
        assertThat(output.isSuccess()).isTrue();
        assertThat(output.result().idUser()).isEqualTo("u-1");
        assertThat(output.result().nickname()).isEqualTo("adrian");
        assertThat(output.result().stats().wins()).isZero();
        assertThat(store.findByUserId("u-1")).isPresent();
    }

    @Test
    @DisplayName("Debe devolver 400 Bad Request si faltan idUser o nickname")
    void shouldReturnBadRequestWhenFieldsMissing() {
        CreatePlayerOperation operation = new CreatePlayerOperation(inMemoryStore(new HashMap<>()));

        assertThat(operation.execute(null).status()).isEqualTo(400);
        assertThat(operation.execute(new CreatePlayerInput("", "adrian")).status()).isEqualTo(400);
        assertThat(operation.execute(new CreatePlayerInput("u-1", " ")).status()).isEqualTo(400);
    }

    @Test
    @DisplayName("Debe devolver 409 Conflict si ya existe un jugador para ese idUser")
    void shouldReturnConflictWhenPlayerAlreadyExists() {
        Map<String, Player> memory = new HashMap<>();
        memory.put("p-1", new Player("p-1", "u-1", "adrian", new Stats(0, 0, 0)));
        CreatePlayerOperation operation = new CreatePlayerOperation(inMemoryStore(memory));

        Output<Player> output = operation.execute(new CreatePlayerInput("u-1", "adrian"));

        assertThat(output.status()).isEqualTo(409);
        assertThat(output.isSuccess()).isFalse();
    }
}
