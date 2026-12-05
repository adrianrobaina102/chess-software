package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Move;

import java.util.Optional;

public interface ChessBot {
    Optional<Move> chooseMove(GamePosition position);
}
