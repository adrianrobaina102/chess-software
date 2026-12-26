package software.ulpgc.chess.architecture.domain.bot;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;

import java.util.Map;

public class PositionEvaluator {
    private static final int CHECKMATE_SCORE = 100_000;
    private static final Map<Piece, Integer> PIECE_VALUES = Map.ofEntries(
            Map.entry(Piece.WhitePawn, 100), Map.entry(Piece.BlackPawn, -100),
            Map.entry(Piece.WhiteKnight, 320), Map.entry(Piece.BlackKnight, -320),
            Map.entry(Piece.WhiteBishop, 330), Map.entry(Piece.BlackBishop, -330),
            Map.entry(Piece.WhiteRook, 500), Map.entry(Piece.BlackRook, -500),
            Map.entry(Piece.WhiteQueen, 900), Map.entry(Piece.BlackQueen, -900)
    );

    private final CheckDetector checkDetector;

    public PositionEvaluator(CheckDetector checkDetector) {
        this.checkDetector = checkDetector;
    }

    public int evaluate(GamePosition position, boolean noMovesLeft) {
        Color turn = position.state().side();
        if (noMovesLeft) {
            if (!checkDetector.isKingInCheck(position.board(), turn)) return 0;
            return turn == Color.White ? -CHECKMATE_SCORE : CHECKMATE_SCORE;
        }
        return position.board().pieces().values().stream()
                .mapToInt(p -> PIECE_VALUES.getOrDefault(p, 0))
                .sum();
    }
}
