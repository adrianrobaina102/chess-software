package software.ulpgc.chess.architecture.operations.game;

import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.ports.out.persistence.GameStore;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public class GetGameOperation implements Operation<String, GetGameOperation.Output> {
    private final GameStore gameStore;
    private final GameEvaluator evaluator;

    public GetGameOperation(GameStore gameStore, GameEvaluator evaluator) {
        this.gameStore = Objects.requireNonNull(gameStore, "gameStore is required");
        this.evaluator = Objects.requireNonNull(evaluator, "evaluator is required");
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private GameStore gameStore;
        private GameEvaluator evaluator;

        public Builder gameStore(GameStore gameStore) { this.gameStore = gameStore; return this; }
        public Builder evaluator(GameEvaluator evaluator) { this.evaluator = evaluator; return this; }
        public GetGameOperation build() { return new GetGameOperation(gameStore, evaluator); }
    }

    public record Output(String idGame, String fen, String status, String kingSquare, List<String> moves) {
        public Output(String idGame, String fen, String status, String kingSquare) {
            this(idGame, fen, status, kingSquare, List.of());
        }
    }

    @Override
    public Output execute(String idGame) {
        return gameStore.load(idGame)
                .map(pos -> evaluator.toOutput(idGame, pos, gameStore.loadMoves(idGame)))
                .orElseThrow(() -> new NoSuchElementException("Partida no encontrada: " + idGame));
    }
}
