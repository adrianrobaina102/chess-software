package tests.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.ChessMoveValidator;
import software.ulpgc.chess.architecture.operations.board.MovePieceOperation;
import software.ulpgc.chess.architecture.operations.board.MovePieceOperation.Input;
import software.ulpgc.chess.infrastructure.adapters.in.deserializers.FenBoardDeserializer;
import software.ulpgc.chess.infrastructure.adapters.in.deserializers.FenGamePositionDeserializer;
import software.ulpgc.chess.infrastructure.adapters.in.deserializers.FenStateDeserializer;
import software.ulpgc.chess.infrastructure.adapters.in.deserializers.UciMoveDeserializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenBoardSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenGamePositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenStateSerializer;

import static org.assertj.core.api.Assertions.assertThat;

public class MovePieceOperationTest {

    private MovePieceOperation operation;

    @BeforeEach
    void setUp() {
        operation = new MovePieceOperation(
                new FenGamePositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer()),
                new UciMoveDeserializer(),
                new FenGamePositionSerializer(new FenBoardSerializer(), new FenStateSerializer()),
                new ChessMoveValidator()
        );
    }

    @Test
    @DisplayName("Debe aplicar el movimiento e2e4 desde la posicion inicial y pasar el turno a negras")
    void shouldMovePawnFromE2ToE4() {
        String initialFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        String uciMove = "e2e4";

        String resultFen = operation.execute(new Input(initialFen, uciMove));

        assertThat(resultFen).isEqualTo("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
    }

    @Test
    @DisplayName("Debe aplicar una respuesta de las negras g8f6 y devolver el turno a blancas")
    void shouldMoveBlackKnightFromG8ToF6() {
        String boardFen = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1";
        String uciMove = "g8f6";

        String resultFen = operation.execute(new Input(boardFen, uciMove));

        assertThat(resultFen).isEqualTo("rnbqkb1r/pppppppp/5n2/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 1 2");
    }

    @Test
    @DisplayName("No debe modificar el tablero si el movimiento es invalido")
    void shouldKeepBoardUnchangedWhenMoveIsInvalid() {
        String initialFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        String illegalMove = "e2e5";

        String resultFen = operation.execute(new Input(initialFen, illegalMove));

        assertThat(resultFen).isEqualTo(initialFen);
    }

    @Test
    @DisplayName("No debe permitir mover una pieza fuera de su turno")
    void shouldRejectMoveWhenNotPiecesTurn() {
        String blackTurnFen = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1";

        String resultFen = operation.execute(new Input(blackTurnFen, "d2d4"));

        assertThat(resultFen).isEqualTo(blackTurnFen);
    }
}
