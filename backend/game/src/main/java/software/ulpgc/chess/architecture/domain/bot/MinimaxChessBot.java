package software.ulpgc.chess.architecture.domain.bot;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.ports.in.ChessBot;

import java.util.List;
import java.util.Optional;

public class MinimaxChessBot implements ChessBot {
    private final int maxDepth;
    private final LegalMoveGenerator moveGenerator;
    private final PositionEvaluator evaluator;

    public MinimaxChessBot(LegalMoveGenerator moveGenerator, PositionEvaluator evaluator) {
        this(moveGenerator, evaluator, 3);
    }

    public MinimaxChessBot(LegalMoveGenerator moveGenerator, PositionEvaluator evaluator, int maxDepth) {
        this.moveGenerator = moveGenerator;
        this.evaluator = evaluator;
        this.maxDepth = maxDepth;
    }

    @Override
    public Optional<Move> chooseMove(GamePosition position) {
        List<Move> moves = moveGenerator.generate(position);
        if (moves.isEmpty()) return Optional.empty();

        boolean maximizing = position.state().side() == Color.White;
        Move bestMove = null;
        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (Move move : moves) {
            int score = minimax(position.move(move), maxDepth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, !maximizing);
            if ((maximizing && score > bestScore) || (!maximizing && score < bestScore)) {
                bestScore = score;
                bestMove = move;
            }
        }
        return Optional.ofNullable(bestMove);
    }

    private int minimax(GamePosition position, int depth, int alpha, int beta, boolean maximizing) {
        List<Move> moves = moveGenerator.generate(position);
        if (depth == 0 || moves.isEmpty()) return evaluator.evaluate(position, moves.isEmpty());

        int best = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (Move move : moves) {
            int score = minimax(position.move(move), depth - 1, alpha, beta, !maximizing);
            best = maximizing ? Math.max(best, score) : Math.min(best, score);
            if (maximizing) alpha = Math.max(alpha, best);
            else beta = Math.min(beta, best);
            if (beta <= alpha) break;
        }
        return best;
    }
}
