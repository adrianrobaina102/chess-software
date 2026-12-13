package software.ulpgc.chess.architecture.operations.game;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.ports.in.MoveDeserializer;
import software.ulpgc.chess.architecture.ports.out.events.GameObservable;
import software.ulpgc.chess.architecture.ports.out.persistence.GameStore;

import java.util.NoSuchElementException;
import java.util.Objects;

public class PlayMoveOperation implements Operation<PlayMoveOperation.Input, GetGameOperation.Output> {
    public record Input(String idGame, String move) {}

    private final GameStore gameStore;
    private final MoveDeserializer moveDeserializer;
    private final MoveValidator moveValidator;
    private final GameObservable observable;
    private final GameEvaluator evaluator;

    public PlayMoveOperation(GameStore gameStore, MoveDeserializer moveDeserializer, MoveValidator moveValidator, GameObservable observable, GameEvaluator evaluator) {
        this.gameStore = Objects.requireNonNull(gameStore, "gameStore is required");
        this.moveDeserializer = Objects.requireNonNull(moveDeserializer, "moveDeserializer is required");
        this.moveValidator = Objects.requireNonNull(moveValidator, "moveValidator is required");
        this.observable = Objects.requireNonNull(observable, "gameListener is required");
        this.evaluator = Objects.requireNonNull(evaluator, "evaluator is required");
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private GameStore gameStore;
        private MoveDeserializer moveDeserializer;
        private MoveValidator moveValidator;
        private GameObservable observable;
        private GameEvaluator evaluator;

        public Builder gameStore(GameStore gameStore) { this.gameStore = gameStore; return this; }
        public Builder moveDeserializer(MoveDeserializer moveDeserializer) { this.moveDeserializer = moveDeserializer; return this; }
        public Builder moveValidator(MoveValidator moveValidator) { this.moveValidator = moveValidator; return this; }
        public Builder gameListener(GameObservable observable) { this.observable = observable; return this; }
        public Builder evaluator(GameEvaluator evaluator) { this.evaluator = evaluator; return this; }
        public PlayMoveOperation build() { return new PlayMoveOperation(gameStore, moveDeserializer, moveValidator, observable, evaluator); }
    }

    @Override
    public GetGameOperation.Output execute(Input input) {
        GamePosition position = gameStore.load(input.idGame())
                .orElseThrow(() -> new NoSuchElementException("Partida no encontrada: " + input.idGame()));
        Move move = moveDeserializer.deserialize(input.move());
        if (!isLegalMove(position, move)) {
            throw new IllegalArgumentException("Movimiento inválido: " + input.move());
        }
        GamePosition next = position.move(move);
        observable.notifyObservers(input.idGame(), next);
        gameStore.appendMove(input.idGame(), input.move());
        return evaluator.toOutput(input.idGame(), next, gameStore.loadMoves(input.idGame()));
    }

    private boolean isLegalMove(GamePosition position, Move move) {
        Piece piece = position.board().pieceAt(move.from());
        return piece != null && piece.color() == position.state().side() && moveValidator.isValid(position, move);
    }
}
