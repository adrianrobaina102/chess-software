package software.ulpgc.chess.architecture.ports.out.serializers;

import software.ulpgc.chess.architecture.model.board.Square;

public interface PositionSerializer {
    String serialize(Square square);
}
