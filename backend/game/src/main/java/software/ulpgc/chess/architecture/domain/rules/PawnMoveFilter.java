package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.board.*;

import java.util.List;
import java.util.stream.Stream;

public class PawnMoveFilter {
    public List<Square> filter(Board board, Square from, List<List<Square>> paths, Square enPassantSquare) {
        return filterPawnPath(paths.stream().flatMap(List::stream).toList(), board, from, enPassantSquare);
    }

    private List<Square> filterPawnPath(List<Square> path, Board board, Square from, Square enPassantSquare) {
        Color myColor = board.pieceAt(from).color();
        int maxForward = isInitialPawnRank(board, from) ? 2 : 1;

        List<Square> forward = path.stream()
                .filter(s -> s.file() == from.file())
                .limit(maxForward)
                .takeWhile(s -> board.pieceAt(s) == null)
                .toList();

        List<Square> captures = path.stream()
                .filter(s -> s.file() != from.file())
                .filter(s -> isEnemyAt(board, s, myColor) || s.equals(enPassantSquare))
                .toList();

        return Stream.concat(forward.stream(), captures.stream()).toList();
    }

    private boolean isEnemyAt(Board board, Square square, Color myColor) {
        Piece target = board.pieceAt(square);
        return target != null && target.color() != myColor;
    }

    private boolean isInitialPawnRank(Board board, Square from) {
        Color color = board.pieceAt(from).color();
        return (from.rank() == Rank.R2 && color == Color.White)
                || (from.rank() == Rank.R7 && color == Color.Black);
    }
}
