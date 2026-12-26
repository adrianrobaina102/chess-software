package tests.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.*;
import software.ulpgc.chess.architecture.domain.bot.LegalMoveGenerator;
import software.ulpgc.chess.architecture.domain.bot.RandomChessBot;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.bot.BotDifficulty;
import software.ulpgc.chess.architecture.operations.game.GameEvaluator;
import software.ulpgc.chess.architecture.operations.game.GetGameOperation;
import software.ulpgc.chess.architecture.operations.game.PlayBotMoveOperation;
import software.ulpgc.chess.architecture.ports.out.events.GameObservable;
import software.ulpgc.chess.architecture.ports.out.events.GameObserver;
import software.ulpgc.chess.architecture.ports.out.persistence.GameStore;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.*;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlayBotMoveOperationTest {

    @Test
    void shouldPlayBotMoveAndNotifyObservers() {
        Map<String, GamePosition> saved = new HashMap<>();
        saved.put("g1", GamePosition.initial());
        List<String> moves = new ArrayList<>();
        GameStore store = new GameStore() {
            @Override public void save(String id, GamePosition p) { saved.put(id, p); }
            @Override public Optional<GamePosition> load(String id) { return Optional.ofNullable(saved.get(id)); }
            @Override public void appendMove(String id, String m) { moves.add(m); }
            @Override public List<String> loadMoves(String id) { return List.copyOf(moves); }
        };
        MoveValidator pseudo = new PseudoLegalMoveValidator();
        CheckDetector check = new CheckDetector(pseudo);
        MoveValidator validator = new ChessMoveValidator(pseudo, check);
        GameEvaluator evaluator = new GameEvaluator(
                new FenGamePositionSerializer(new FenBoardSerializer(), new FenStateSerializer()),
                new GameStatusEvaluator(validator, check), check, new AlgebraicPositionSerializer()
        );
        List<String> notified = new ArrayList<>();
        GameObservable obs = new GameObservable() {
            @Override public void notifyObservers(String id, GamePosition p) { notified.add(id); }
            @Override public void addObserver(String id, GameObserver o) {}
            @Override public void removeObserver(String id, GameObserver o) {}
        };
        PlayBotMoveOperation op = new PlayBotMoveOperation(
                store, Map.of(BotDifficulty.MEDIUM, new RandomChessBot(new LegalMoveGenerator(validator))), evaluator, obs
        );

        GetGameOperation.Output out = op.execute(new PlayBotMoveOperation.Input("g1", BotDifficulty.VERY_EASY));

        assertThat(out.moves()).hasSize(1);
        assertThat(notified).containsExactly("g1");
        assertThatThrownBy(() -> op.execute(new PlayBotMoveOperation.Input("", BotDifficulty.EASY)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> op.execute(new PlayBotMoveOperation.Input("missing", BotDifficulty.EASY)))
                .isInstanceOf(NoSuchElementException.class);
    }
}
