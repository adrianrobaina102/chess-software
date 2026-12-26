package software.ulpgc.chess.architecture.domain.bot;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;

public class LegalMoveGenerator {
    private final MoveValidator validator;

    public LegalMoveGenerator(MoveValidator validator) {
        this.validator = validator;
    }

    public List<Move> generate(GamePosition position) {
        Color turn = position.state().side();
        List<Move> moves = new ArrayList<>();
        position.board().pieces().forEach((from, piece) -> {
            if (piece.color() == turn) {
                for (Square to : validator.validMoves(position, from)) {
                    moves.add(new Move(from, to));
                }
            }
        });
        return moves;
    }
}
