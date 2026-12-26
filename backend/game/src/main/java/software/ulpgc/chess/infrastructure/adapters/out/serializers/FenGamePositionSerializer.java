package software.ulpgc.chess.infrastructure.adapters.out.serializers;

import software.ulpgc.chess.architecture.ports.out.serializers.BoardSerializer;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;
import software.ulpgc.chess.architecture.ports.out.serializers.StateSerializer;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.ports.out.serializers.BoardSerializer;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;
import software.ulpgc.chess.architecture.ports.out.serializers.StateSerializer;

public class FenGamePositionSerializer implements GamePositionSerializer {
    private final BoardSerializer boardSerializer;
    private final StateSerializer stateSerializer;

    public FenGamePositionSerializer(BoardSerializer boardSerializer, StateSerializer stateSerializer) {
        this.boardSerializer = boardSerializer;
        this.stateSerializer = stateSerializer;
    }

    @Override
    public String serialize(GamePosition gamePosition) {
        return boardSerializer.serialize(gamePosition.board())
                + " "
                + stateSerializer.serialize(gamePosition.state());
    }
}
