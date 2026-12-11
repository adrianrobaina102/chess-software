package software.ulpgc.chess.architecture.operations.game;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.GameStatusEvaluator;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.GameStatus;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.bot.BotDifficulty;
import software.ulpgc.chess.architecture.ports.in.ChessBot;
import software.ulpgc.chess.architecture.ports.out.events.GameObservable;
import software.ulpgc.chess.architecture.ports.out.serializers.GamePositionSerializer;
import software.ulpgc.chess.architecture.ports.out.persistence.GameStore;
import software.ulpgc.chess.architecture.ports.out.serializers.PositionSerializer;
import software.ulpgc.chess.architecture.operations.Operation;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public class PlayBotMoveOperation implements Operation<PlayBotMoveOperation.Input, GetGameOperation.Output> {
    public record Input(String idGame, BotDifficulty difficulty) {}

    private final GameStore store;
    private final Map<BotDifficulty, ChessBot> bots;
    private final GamePositionSerializer serializer;
    private final GameStatusEvaluator statusEvaluator;
    private final CheckDetector checkDetector;
    private final PositionSerializer positionSerializer;
    private final GameObservable observable;

    public PlayBotMoveOperation(
            GameStore store,
            Map<BotDifficulty, ChessBot> bots,
            GamePositionSerializer serializer,
            GameStatusEvaluator statusEvaluator,
            CheckDetector checkDetector,
            PositionSerializer positionSerializer,
            GameObservable observable
    ) {
        this.store = store;
        this.bots = bots;
        this.serializer = serializer;
        this.statusEvaluator = statusEvaluator;
        this.checkDetector = checkDetector;
        this.positionSerializer = positionSerializer;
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
        return buildOutput(input.idGame(), next);
    }

    private String toUci(Move move) {
        String base = positionSerializer.serialize(move.from()) + positionSerializer.serialize(move.to());
        return move.promotion() != null ? base + Character.toLowerCase(move.promotion().symbol()) : base;
    }

    private GetGameOperation.Output buildOutput(String idGame, GamePosition position) {
        GameStatus status = statusEvaluator.evaluate(position);
        String kingSquare = resolveKingSquare(position, status);
        return new GetGameOperation.Output(idGame, serializer.serialize(position), status.name(), kingSquare, store.loadMoves(idGame));
    }

    private String resolveKingSquare(GamePosition position, GameStatus status) {
        if (status != GameStatus.Check && status != GameStatus.Checkmate) return null;
        Color side = position.state().side();
        Piece king = side == Color.White ? Piece.WhiteKing : Piece.BlackKing;
        return position.board().pieces().entrySet().stream()
                .filter(e -> e.getValue() == king)
                .map(Map.Entry::getKey)
                .findFirst()
                .map(positionSerializer::serialize)
                .orElse(null);
    }
}
