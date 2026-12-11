package software.ulpgc.chess.infrastructure.adapters.out.serializers;

import software.ulpgc.chess.architecture.ports.out.serializers.MoveSerializer;

import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.ports.out.serializers.MoveSerializer;

public class UciMoveSerializer implements MoveSerializer {
    @Override
    public String serialize(Move move) {
        AlgebraicPositionSerializer positionSerializer = new AlgebraicPositionSerializer();
        return positionSerializer.serialize(move.from()) + positionSerializer.serialize(move.to());
    }
}
