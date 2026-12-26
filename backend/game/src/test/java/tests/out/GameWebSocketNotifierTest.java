package tests.out;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.*;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.ports.out.events.GameObserver;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.*;
import software.ulpgc.chess.infrastructure.adapters.out.ws.GameEventPayloadSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.ws.GameWebSocketNotifier;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GameWebSocketNotifierTest {

    @Test
    void shouldSerializePayloadAndNotifyRegisteredObservers() {
        MoveValidator pseudo = new PseudoLegalMoveValidator();
        CheckDetector check = new CheckDetector(pseudo);
        MoveValidator validator = new ChessMoveValidator(pseudo, check);
        GameEventPayloadSerializer serializer = new GameEventPayloadSerializer(
                new Gson(),
                new FenGamePositionSerializer(new FenBoardSerializer(), new FenStateSerializer()),
                new GameStatusEvaluator(validator, check),
                check,
                new AlgebraicPositionSerializer()
        );
        GameWebSocketNotifier notifier = new GameWebSocketNotifier(serializer);
        List<String> payloads = new ArrayList<>();
        GameObserver observer = (idGame, payload) -> payloads.add(idGame + ":" + payload);

        notifier.addObserver("g1", observer);
        notifier.notifyObservers("g1", GamePosition.initial());
        notifier.removeObserver("g1", observer);
        notifier.notifyObservers("g1", GamePosition.initial());

        assertThat(payloads).hasSize(1);
        assertThat(payloads.getFirst()).contains("\"idGame\":\"g1\"").contains("\"status\":\"Playing\"");
    }
}
