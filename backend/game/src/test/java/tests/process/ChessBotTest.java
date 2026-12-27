package tests.process;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.ChessMoveValidator;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.domain.PseudoLegalMoveValidator;
import software.ulpgc.chess.architecture.domain.bot.GreedyChessBot;
import software.ulpgc.chess.architecture.domain.bot.LegalMoveGenerator;
import software.ulpgc.chess.architecture.domain.bot.MinimaxChessBot;
import software.ulpgc.chess.architecture.domain.bot.PositionEvaluator;
import software.ulpgc.chess.architecture.domain.bot.RandomChessBot;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.board.State;

import java.util.Optional;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

public class ChessBotTest {

    private final MoveValidator pseudo = new PseudoLegalMoveValidator();
    private final CheckDetector checkDetector = new CheckDetector(pseudo);
    private final MoveValidator validator = new ChessMoveValidator(pseudo, checkDetector);
    private final LegalMoveGenerator moveGenerator = new LegalMoveGenerator(validator);
    private final PositionEvaluator evaluator = new PositionEvaluator(checkDetector);

    @Test
    @DisplayName("RandomChessBot devuelve una jugada legal en la posición inicial")
    void randomBotShouldReturnLegalMove() {
        RandomChessBot bot = new RandomChessBot(moveGenerator, new Random(42));
        Optional<Move> move = bot.chooseMove(GamePosition.initial());

        assertThat(move).isPresent();
        assertThat(validator.validMoves(GamePosition.initial(), move.get().from()))
                .contains(move.get().to());
    }

    @Test
    @DisplayName("GreedyChessBot captura la dama rival indefensa")
    void greedyBotShouldCaptureFreeQueen() {
        Board board = Board.builder()
                .put("e1", Piece.WhiteKing)
                .put("e8", Piece.BlackKing)
                .put("d4", Piece.WhiteRook)
                .put("d7", Piece.BlackQueen)
                .build();
        GamePosition position = new GamePosition(board, State.init());
        GreedyChessBot bot = new GreedyChessBot(moveGenerator, evaluator);

        Optional<Move> move = bot.chooseMove(position);

        assertThat(move).contains(new Move(Square.at("d4"), Square.at("d7")));
    }

    @Test
    @DisplayName("MinimaxChessBot encuentra mate en 1")
    void minimaxBotShouldFindMateInOne() {
        Board board = Board.builder()
                .put("h1", Piece.WhiteKing)
                .put("h8", Piece.BlackKing)
                .put("g6", Piece.WhiteKing == null ? Piece.WhiteRook : Piece.WhiteQueen)
                .put("f7", Piece.WhiteRook)
                .build();
        GamePosition position = new GamePosition(board, State.init());
        MinimaxChessBot bot = new MinimaxChessBot(moveGenerator, evaluator);

        Optional<Move> move = bot.chooseMove(position);

        assertThat(move).isPresent();
        GamePosition after = position.move(move.get());
        assertThat(moveGenerator.generate(after)).isEmpty();
        assertThat(checkDetector.isKingInCheck(after.board(), after.state().side())).isTrue();
        assertThat(bot.chooseMove(after)).isEmpty();

        MinimaxChessBot blackBot = new MinimaxChessBot(moveGenerator, evaluator, 2);
        Board blackBoard = Board.builder()
                .put("e1", Piece.WhiteKing)
                .put("e8", Piece.BlackKing)
                .put("d5", Piece.BlackQueen)
                .put("d2", Piece.WhiteRook)
                .build();
        GamePosition blackTurn = new GamePosition(blackBoard, State.init().nextTurn(new Move(Square.at("e2"), Square.at("e4"))));
        assertThat(blackBot.chooseMove(blackTurn)).isPresent();
    }
}
