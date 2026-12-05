package software.ulpgc.chess.architecture.domain.bot;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.ports.in.ChessBot;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class GreedyChessBot implements ChessBot {
    private final LegalMoveGenerator moveGenerator;
    private final PositionEvaluator evaluator;

    public GreedyChessBot(LegalMoveGenerator moveGenerator, PositionEvaluator evaluator) {
        this.moveGenerator = moveGenerator;
        this.evaluator = evaluator;
    }

    @Override
    public Optional<Move> chooseMove(GamePosition position) {
        List<Move> moves = moveGenerator.generate(position);
        if (moves.isEmpty()) return Optional.empty();

        boolean maximizing = position.state().side() == Color.White;
        Comparator<Move> byScore = Comparator.comparingInt(m -> scoreAfter(position.move(m)));
        return maximizing ? moves.stream().max(byScore) : moves.stream().min(byScore);
    }

    private int scoreAfter(GamePosition nextPosition) {
        boolean noMovesLeft = moveGenerator.generate(nextPosition).isEmpty();
        return evaluator.evaluate(nextPosition, noMovesLeft);
    }
}
