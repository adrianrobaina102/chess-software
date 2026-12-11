package software.ulpgc.chess.architecture.operations.board;

import software.ulpgc.chess.architecture.operations.Operation;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.State;
import software.ulpgc.chess.architecture.ports.out.serializers.BoardSerializer;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;

public class GetInitialBoardOperation implements Operation<Void, String> {
    private final GamePositionSerializer serializer;

    public GetInitialBoardOperation(GamePositionSerializer serializer) {
        this.serializer = serializer;
    }
    @Override
    public String execute(Void input) {
        return this.serializer.serialize(new GamePosition(Board.initial(), State.init()));
    }
}
