package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Stats;
import software.ulpgc.chess.architecture.ports.PlayerStore;
import software.ulpgc.chess.architecture.usecases.GetPlayerUseCase;
import software.ulpgc.chess.architecture.usecases.Output;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class GetPlayerUseCaseTest {

    private PlayerStore inMemoryStore(Map<String, Player> byId) {
        return new PlayerStore() {
            @Override public void save(Player player) { byId.put(player.idPlayer(), player); }
            @Override public Optional<Player> findById(String idPlayer) { return Optional.ofNullable(byId.get(idPlayer)); }
            @Override public Optional<Player> findByUserId(String idUser) {
                return byId.values().stream().filter(p -> p.idUser().equals(idUser)).findFirst();
            }
            @Override public void close() {}
        };
    }

    @Test
    @DisplayName("Debe encontrar jugador por idPlayer o idUser y devolver 200 OK")
    void shouldFindPlayerByIdOrUserId() {
        Map<String, Player> memory = new HashMap<>();
        Player player = new Player("p-1", "u-1", "adrian", new Stats(2, 1, 0));
        memory.put("p-1", player);
        GetPlayerUseCase useCase = new GetPlayerUseCase(inMemoryStore(memory));

        Output<Player> byPlayerId = useCase.execute("p-1");
        Output<Player> byUserId = useCase.execute("u-1");

        assertThat(byPlayerId.status()).isEqualTo(200);
        assertThat(byPlayerId.result()).isEqualTo(player);
        assertThat(byUserId.status()).isEqualTo(200);
        assertThat(byUserId.result()).isEqualTo(player);
    }

    @Test
    @DisplayName("Debe devolver 400 si el id viene vacío y 404 si no existe")
    void shouldReturnBadRequestOrNotFound() {
        GetPlayerUseCase useCase = new GetPlayerUseCase(inMemoryStore(new HashMap<>()));

        assertThat(useCase.execute("").status()).isEqualTo(400);
        assertThat(useCase.execute("missing").status()).isEqualTo(404);
    }
}
