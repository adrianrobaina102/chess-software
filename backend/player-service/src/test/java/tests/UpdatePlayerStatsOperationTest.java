package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.MatchOutcome;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Stats;
import software.ulpgc.chess.architecture.model.input.UpdateStatsInput;
import software.ulpgc.chess.architecture.ports.out.PlayerStore;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.operations.UpdatePlayerStatsOperation;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class UpdatePlayerStatsOperationTest {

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
    @DisplayName("Debe incrementar wins, losses o draws y persistir el jugador actualizado")
    void should_update_and_persist_player_stats() {
        Map<String, Player> db = new HashMap<>();
        db.put("p1", new Player("p1", "u1", "Magnus", new Stats(1, 0, 2)));
        UpdatePlayerStatsOperation operation = new UpdatePlayerStatsOperation(inMemoryStore(db));

        Output<Player> winOut = operation.execute(new UpdateStatsInput("p1", MatchOutcome.WIN));
        assertThat(winOut.status()).isEqualTo(200);
        assertThat(winOut.result().stats()).isEqualTo(new Stats(2, 0, 2));
        assertThat(db.get("p1").stats()).isEqualTo(new Stats(2, 0, 2));

        Output<Player> lossOut = operation.execute(new UpdateStatsInput("p1", MatchOutcome.LOSS));
        assertThat(lossOut.status()).isEqualTo(200);
        assertThat(lossOut.result().stats()).isEqualTo(new Stats(2, 0, 3));

        Output<Player> drawOut = operation.execute(new UpdateStatsInput("p1", MatchOutcome.DRAW));
        assertThat(drawOut.status()).isEqualTo(200);
        assertThat(drawOut.result().stats()).isEqualTo(new Stats(2, 1, 3));
    }

    @Test
    @DisplayName("Debe devolver 400 Bad Request si outcome es null o idPlayer está vacío")
    void should_return_bad_request_when_input_invalid() {
        Map<String, Player> db = new HashMap<>();
        UpdatePlayerStatsOperation operation = new UpdatePlayerStatsOperation(inMemoryStore(db));

        Output<Player> nullOutcome = operation.execute(new UpdateStatsInput("p1", null));
        assertThat(nullOutcome.status()).isEqualTo(400);

        Output<Player> blankId = operation.execute(new UpdateStatsInput("  ", MatchOutcome.WIN));
        assertThat(blankId.status()).isEqualTo(400);
    }

    @Test
    @DisplayName("Debe devolver 404 Not Found si el jugador no existe")
    void should_return_not_found_when_player_missing() {
        Map<String, Player> db = new HashMap<>();
        UpdatePlayerStatsOperation operation = new UpdatePlayerStatsOperation(inMemoryStore(db));

        Output<Player> output = operation.execute(new UpdateStatsInput("unknown", MatchOutcome.WIN));
        assertThat(output.status()).isEqualTo(404);
    }
}
