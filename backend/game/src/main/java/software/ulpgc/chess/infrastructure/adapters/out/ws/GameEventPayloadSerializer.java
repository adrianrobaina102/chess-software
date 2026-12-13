package software.ulpgc.chess.infrastructure.adapters.out.ws;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.GameStatusEvaluator;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;
import software.ulpgc.chess.architecture.ports.out.serializers.PositionSerializer;

import java.util.Map;

public class GameEventPayloadSerializer {
    private final Gson gson;
    private final GamePositionSerializer gamePositionSerializer;
    private final GameStatusEvaluator statusEvaluator;
    private final CheckDetector checkDetector;
    private final PositionSerializer positionSerializer;

    public GameEventPayloadSerializer(Gson gson, GamePositionSerializer gamePositionSerializer, GameStatusEvaluator statusEvaluator, CheckDetector checkDetector, PositionSerializer positionSerializer) {
        this.gson = gson;
        this.gamePositionSerializer = gamePositionSerializer;
        this.statusEvaluator = statusEvaluator;
        this.checkDetector = checkDetector;
        this.positionSerializer = positionSerializer;
    }

    public String serialize(String idGame, GamePosition gamePosition) {
        return gson.toJson(Map.of(
                "idGame", idGame,
                "fen", gamePositionSerializer.serialize(gamePosition),
                "status", statusEvaluator.evaluate(gamePosition).name(),
                "kingSquare", checkDetector.findKingSquare(gamePosition.board(), gamePosition.state().side())
                        .map(positionSerializer::serialize)
                        .orElse("")
        ));
    }
}
