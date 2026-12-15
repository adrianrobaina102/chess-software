package tests.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.FamousGame;
import software.ulpgc.chess.architecture.operations.game.GetFamousGamesOperation;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GetFamousGamesOperationTest {

    @Test
    void shouldReturnAllFamousGamesFromProvider() {
        FamousGame sample = new FamousGame("id1", "Opera", "Morphy vs Duke", "1-0", List.of("e2e4"));
        GetFamousGamesOperation op = new GetFamousGamesOperation(() -> List.of(sample));

        assertThat(op.execute(null)).containsExactly(sample);
    }
}
