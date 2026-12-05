package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.CastlingRule;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;

public class ChessMoveValidator implements MoveValidator {
    private final MoveValidator pseudoLegalValidator;
    private final CheckDetector checkDetector;
    private final CastlingRule castlingRule;

    public ChessMoveValidator() {
        this(new PseudoLegalMoveValidator());
    }

    public ChessMoveValidator(MoveValidator pseudoLegalValidator) {
        this(pseudoLegalValidator, new CheckDetector(pseudoLegalValidator));
    }

    public ChessMoveValidator(MoveValidator pseudoLegalValidator, CheckDetector checkDetector) {
        this.pseudoLegalValidator = pseudoLegalValidator;
        this.checkDetector = checkDetector;
        this.castlingRule = new CastlingRule(checkDetector);
    }

    @Override
    public List<Square> validMoves(Board board, Square from) {
        if (from == null || board.pieceAt(from) == null) return List.of();
        Piece piece = board.pieceAt(from);
        return pseudoLegalValidator.validMoves(board, from).stream()
                .filter(to -> !checkDetector.isKingInCheck(board.move(from, to), piece.color()))
                .toList();
    }

    @Override
    public List<Square> validMoves(GamePosition position, Square from) {
        if (from == null || position.board().pieceAt(from) == null) return List.of();
        Piece piece = position.board().pieceAt(from);
        List<Square> candidates = (pseudoLegalValidator instanceof PseudoLegalMoveValidator pseudo)
                ? pseudo.validMoves(position.board(), from, position.state().enPassantSquare()).stream()
                        .filter(to -> !checkDetector.isKingInCheck(position.board().move(from, to), piece.color()))
                        .toList()
                : validMoves(position.board(), from);
        List<Square> moves = new ArrayList<>(candidates);
        moves.addAll(castlingRule.validMoves(position, from));
        return List.copyOf(moves);
    }

    @Override
    public boolean isValid(Board board, Move move) {
        return validMoves(board, move.from()).contains(move.to());
    }
}
