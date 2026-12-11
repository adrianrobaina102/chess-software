package tests.out;

import com.google.gson.Gson;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.FamousGame;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.JsonFamousGamesProvider;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonFamousGamesProviderTest {

    @Test
    @DisplayName("Debe cargar las partidas famosas desde /famous-games.json")
    void shouldLoadFamousGamesFromResource() {
        JsonFamousGamesProvider provider = new JsonFamousGamesProvider(new Gson(), "/famous-games.json");

        List<FamousGame> games = provider.loadAll();

        assertThat(games).hasSize(4);
        assertThat(games).extracting(FamousGame::id)
                .containsExactly("opera", "legal", "scholar", "fools");
        assertThat(games.getFirst().white()).isEqualTo("Paul Morphy");
        assertThat(games.getFirst().moves()).isNotEmpty();
    }

    @Test
    @DisplayName("Debe devolver lista vacía si el recurso JSON no existe")
    void shouldReturnEmptyListWhenResourceMissing() {
        JsonFamousGamesProvider provider = new JsonFamousGamesProvider(new Gson(), "/missing.json");

        assertThat(provider.loadAll()).isEmpty();
    }
}
