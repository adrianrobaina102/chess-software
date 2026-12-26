package software.ulpgc.chess.architecture.domain.bot;

import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.ports.in.ChessBot;

import java.util.List;
import java.util.Optional;
import java.util.Random;

public class CaptureFirstChessBot implements ChessBot {
    private final LegalMoveGenerator moveGenerator;
    private final Random random;

    public CaptureFirstChessBot(LegalMoveGenerator moveGenerator) {
        this(moveGenerator, new Random());
    }

    public CaptureFirstChessBot(LegalMoveGenerator moveGenerator, Random random) {
        this.moveGenerator = moveGenerator;
        this.random = random;
    }

    @Override
    public Optional<Move> chooseMove(GamePosition position) {
        List<Move> moves = moveGenerator.generate(position);
        if (moves.isEmpty()) return Optional.empty();

        List<Move> captures = moves.stream()
                .filter(m -> position.board().pieceAt(m.to()) != null)
                .toList();
        List<Move> pool = captures.isEmpty() ? moves : captures;
        return Optional.of(pool.get(random.nextInt(pool.size())));
    }
}
