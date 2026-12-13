package software.ulpgc.chess.architecture.operations.game;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.GameStatusEvaluator;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;
import software.ulpgc.chess.architecture.ports.out.serializers.PositionSerializer;

import java.util.List;

public record GameEvaluator(
        GamePositionSerializer gamePositionSerializer,
        GameStatusEvaluator gameStatusEvaluator,
        CheckDetector checkDetector,
        PositionSerializer positionSerializer
) {
    public GetGameOperation.Output toOutput(String idGame, GamePosition position, List<String> moves) {
        String status = gameStatusEvaluator.evaluate(position).name();
        String fen = gamePositionSerializer.serialize(position);
        String kingSquare = checkDetector.findKingSquare(position.board(), position.state().side())
                .map(positionSerializer::serialize)
                .orElse("");
        return new GetGameOperation.Output(idGame, fen, status, kingSquare, moves != null ? List.copyOf(moves) : List.of());
    }
}
