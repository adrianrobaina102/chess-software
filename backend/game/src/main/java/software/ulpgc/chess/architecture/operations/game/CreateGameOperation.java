package software.ulpgc.chess.architecture.operations.game;

import software.ulpgc.chess.architecture.ports.out.events.GameObservable;
import software.ulpgc.chess.architecture.operations.Operation;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;

import java.util.UUID;
public class CreateGameOperation implements Operation<Void, CreateGameOperation.Output> {
    private final GamePositionSerializer serializer;
    private final GameObservable observable;
    public record Output(String idGame, String fen, String status) {}
    public CreateGameOperation(GamePositionSerializer serializer, GameObservable observable) {
        this.serializer = serializer;
        this.observable = observable;
    }

    @Override
    public Output execute(Void input) {
        String idGame = UUID.randomUUID().toString();
        GamePosition initial = GamePosition.initial();
        observable.notifyObservers(idGame, initial);
        return new Output(idGame, this.serializer.serialize(initial), GameStatus.Playing.name());
    }
}
