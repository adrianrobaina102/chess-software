package software.ulpgc.chess.architecture.operations.game;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.model.bot.BotDifficulty;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.ports.in.ChessBot;
import software.ulpgc.chess.architecture.ports.out.events.GameObservable;
import software.ulpgc.chess.architecture.ports.out.persistence.GameStore;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public class PlayBotMoveOperation implements Operation<PlayBotMoveOperation.Input, GetGameOperation.Output> {
    public record Input(String idGame, BotDifficulty difficulty) {}

    private final GameStore store;
    private final Map<BotDifficulty, ChessBot> bots;
    private final GameEvaluator evaluator;
    private final GameObservable observable;

    public PlayBotMoveOperation(GameStore store, Map<BotDifficulty, ChessBot> bots, GameEvaluator evaluator, GameObservable observable) {
        this.store = store;
        this.bots = bots;
        this.evaluator = evaluator;
        this.observable = observable;
    }

    @Override
    public GetGameOperation.Output execute(Input input) {
        if (input == null || input.idGame() == null || input.idGame().isBlank()) {
            throw new IllegalArgumentException("Game ID is required");
        }
        GamePosition position = store.load(input.idGame())
                .orElseThrow(() -> new NoSuchElementException("Game not found: " + input.idGame()));

        BotDifficulty difficulty = input.difficulty() != null ? input.difficulty() : BotDifficulty.MEDIUM;
        ChessBot bot = bots.getOrDefault(difficulty, bots.get(BotDifficulty.MEDIUM));
        Optional<Move> chosenMove = bot.chooseMove(position);
        GamePosition next = chosenMove.map(position::move).orElse(position);

        store.save(input.idGame(), next);
        chosenMove.ifPresent(move -> store.appendMove(input.idGame(), toUci(move)));
        observable.notifyObservers(input.idGame(), next);
        return evaluator.toOutput(input.idGame(), next, store.loadMoves(input.idGame()));
    }

    private String toUci(Move move) {
        String base = evaluator.positionSerializer().serialize(move.from()) + evaluator.positionSerializer().serialize(move.to());
        return move.promotion() != null ? base + Character.toLowerCase(move.promotion().symbol()) : base;
    }
}
