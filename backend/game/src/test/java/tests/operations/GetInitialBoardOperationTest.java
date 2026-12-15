package tests.operations;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.operations.board.GetInitialBoardOperation;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenBoardSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenGamePositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenStateSerializer;

import static org.assertj.core.api.Assertions.assertThat;

public class GetInitialBoardOperationTest {

    @Test
    @DisplayName("Debe devolver la posicion inicial en notacion FEN con turno y enroques")
    void shouldReturnInitialBoardAsFen() {
        GetInitialBoardOperation operation = new GetInitialBoardOperation(
                new FenGamePositionSerializer(new FenBoardSerializer(), new FenStateSerializer())
        );

        String initialFen = operation.execute();

        assertThat(initialFen).isEqualTo("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
    }
}
