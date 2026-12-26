package software.ulpgc.chess.architecture.operations.board;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.State;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;

public class GetInitialBoardOperation implements Operation<Void, String> {
    private final String initialFen;

    public GetInitialBoardOperation(GamePositionSerializer serializer) {
        this.initialFen = serializer.serialize(new GamePosition(Board.initial(), State.init()));
    }

    @Override
    public String execute(Void input) {
        return initialFen;
    }
}
