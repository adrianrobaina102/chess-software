package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;

public class ChessMoveValidator implements MoveValidator {
    private record CastlingOption(
            CastlingRight right,
            Color side,
            Square kingFrom,
            Square kingTo,
            Square passSquare,
            Square rookFrom,
            Piece rookPiece,
            List<Square> emptySquares) {}

    private static final List<CastlingOption> CASTLING_OPTIONS = List.of(
            new CastlingOption(CastlingRight.WhiteKingSide, Color.White, Square.at("e1"), Square.at("g1"), Square.at("f1"), Square.at("h1"), Piece.WhiteRook, List.of(Square.at("f1"), Square.at("g1"))),
            new CastlingOption(CastlingRight.WhiteQueenSide, Color.White, Square.at("e1"), Square.at("c1"), Square.at("d1"), Square.at("a1"), Piece.WhiteRook, List.of(Square.at("b1"), Square.at("c1"), Square.at("d1"))),
            new CastlingOption(CastlingRight.BlackKingSide, Color.Black, Square.at("e8"), Square.at("g8"), Square.at("f8"), Square.at("h8"), Piece.BlackRook, List.of(Square.at("f8"), Square.at("g8"))),
            new CastlingOption(CastlingRight.BlackQueenSide, Color.Black, Square.at("e8"), Square.at("c8"), Square.at("d8"), Square.at("a8"), Piece.BlackRook, List.of(Square.at("b8"), Square.at("c8"), Square.at("d8")))
    );

    private final MoveValidator pseudoLegalValidator;
    private final CheckDetector checkDetector;

    public ChessMoveValidator() {
        this(new PseudoLegalMoveValidator());
    }

    public ChessMoveValidator(MoveValidator pseudoLegalValidator) {
        this(pseudoLegalValidator, new CheckDetector(pseudoLegalValidator));
    }

    public ChessMoveValidator(MoveValidator pseudoLegalValidator, CheckDetector checkDetector) {
        this.pseudoLegalValidator = pseudoLegalValidator;
        this.checkDetector = checkDetector;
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
        List<Square> moves = new ArrayList<>(validMoves(position.board(), from));
        Piece piece = position.board().pieceAt(from);
        if (piece == Piece.WhiteKing || piece == Piece.BlackKing) {
            moves.addAll(castlingMoves(position, from, piece.color()));
        }
        return List.copyOf(moves);
    }

    private List<Square> castlingMoves(GamePosition position, Square from, Color side) {
        return CASTLING_OPTIONS.stream()
                .filter(option -> option.side() == side && option.kingFrom().equals(from))
                .filter(option -> canCastle(position, option))
                .map(CastlingOption::kingTo)
                .toList();
    }

    private boolean canCastle(GamePosition position, CastlingOption option) {
        Board board = position.board();
        return position.state().castlingRights().contains(option.right())
                && board.pieceAt(option.rookFrom()) == option.rookPiece()
                && option.emptySquares().stream().allMatch(sq -> board.pieceAt(sq) == null)
                && !checkDetector.isKingInCheck(board, option.side())
                && !checkDetector.isKingInCheck(board.move(option.kingFrom(), option.passSquare()), option.side())
                && !checkDetector.isKingInCheck(board.move(option.kingFrom(), option.kingTo()), option.side());
    }

    @Override
    public boolean isValid(Board board, Move move) {
        return validMoves(board, move.from()).contains(move.to());
    }
}
