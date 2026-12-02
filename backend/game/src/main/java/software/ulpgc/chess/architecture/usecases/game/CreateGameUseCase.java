package software.ulpgc.chess.architecture.usecases.game;

import software.ulpgc.chess.architecture.ports.out.GameListener;
import software.ulpgc.chess.architecture.usecases.UseCase;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.ports.out.GamePositionSerializer;

import java.util.UUID;
public class CreateGameUseCase implements UseCase<Void, CreateGameUseCase.Output> {
    private final GamePositionSerializer serializer;
    private final GameListener gameListener;
    public record Output(String idGame, String fen, String status) {}
    public CreateGameUseCase(GamePositionSerializer serializer, GameListener gameListener) {
        this.serializer = serializer;
        this.gameListener = gameListener;
    }

    @Override
    public Output execute(Void input) {
        String idGame = UUID.randomUUID().toString();
        GamePosition initial = GamePosition.initial();
        gameListener.onGameUpdated(idGame, initial);
        return new Output(idGame, this.serializer.serialize(initial), GameStatus.Playing.name());
    }
}
