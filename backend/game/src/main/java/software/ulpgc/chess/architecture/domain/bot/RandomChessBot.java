package software.ulpgc.chess.architecture.domain.bot;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.ports.in.ChessBot;

import java.util.List;
import java.util.Optional;
import java.util.Random;

public class RandomChessBot implements ChessBot {
    private final LegalMoveGenerator moveGenerator;
    private final Random random;

    public RandomChessBot(LegalMoveGenerator moveGenerator) {
        this(moveGenerator, new Random());
    }

    public RandomChessBot(LegalMoveGenerator moveGenerator, Random random) {
        this.moveGenerator = moveGenerator;
        this.random = random;
    }

    @Override
    public Optional<Move> chooseMove(GamePosition position) {
        List<Move> moves = moveGenerator.generate(position);
        if (moves.isEmpty()) return Optional.empty();
        return Optional.of(moves.get(random.nextInt(moves.size())));
    }
}
