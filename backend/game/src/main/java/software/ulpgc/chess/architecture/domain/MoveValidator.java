package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;

public interface MoveValidator {
    List<Square> validMoves(Board board, Square from);
    boolean isValid(Board board, Move move);

    default List<Square> validMoves(GamePosition position, Square from) {
        return validMoves(position.board(), from);
    }

    default boolean isValid(GamePosition position, Move move) {
        return validMoves(position, move.from()).contains(move.to());
    }
}
