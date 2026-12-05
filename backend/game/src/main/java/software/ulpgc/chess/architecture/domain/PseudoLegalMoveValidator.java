package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.PathGenerator;
import software.ulpgc.chess.architecture.domain.rules.*;
import software.ulpgc.chess.architecture.model.board.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static software.ulpgc.chess.architecture.model.board.Piece.*;

public class PseudoLegalMoveValidator implements MoveValidator {
    private final Map<Piece, PieceRule> pieceRules;

    public PseudoLegalMoveValidator() {
        this(initialMap());
    }

    public PseudoLegalMoveValidator(Map<Piece, PieceRule> pieceRules) {
        this.pieceRules = Map.copyOf(pieceRules);
    }

    private static Map<Piece, PieceRule> initialMap() {
        PathGenerator singleStep = new SingleStepPathGenerator();
        PathGenerator sliding  = new SlidingPathGenerator();
        PieceRule rookRule = new RookRule(sliding);
        PieceRule bishopRule = new BishopRule(sliding);
        PieceRule queenRule = new QueenRule(sliding);
        PieceRule knightRule = new KnightRule(singleStep);
        PieceRule kingRule = new KingRule(singleStep);

        return Map.ofEntries(
                Map.entry(WhiteRook, rookRule),
                Map.entry(BlackRook, rookRule),
                Map.entry(WhiteKnight, knightRule),
                Map.entry(BlackKnight, knightRule),
                Map.entry(WhiteBishop, bishopRule),
                Map.entry(BlackBishop, bishopRule),
                Map.entry(WhiteQueen, queenRule),
                Map.entry(BlackQueen, queenRule),
                Map.entry(WhiteKing, kingRule),
                Map.entry(BlackKing, kingRule),
                Map.entry(WhitePawn, new PawnRule(Color.White, singleStep)),
                Map.entry(BlackPawn, new PawnRule(Color.Black, singleStep))
        );
    }

    @Override
    public List<Square> validMoves(Board board, Square from) {
        return validMoves(board, from, null);
    }

    public List<Square> validMoves(Board board, Square from, Square enPassantSquare) {
        if (from == null || board.pieceAt(from) == null) return List.of();
        Piece piece = board.pieceAt(from);
        PieceRule rule = pieceRules.get(piece);
        if (rule == null) return List.of();
        List<List<Square>> paths = rule.possibleMoves(from);
        return piece.isPawn()
                ? filterPawnMoves(board, from, paths, enPassantSquare)
                : filterStandardMoves(board, from, paths);
    }

    @Override
    public boolean isValid(Board board, Move move) {
        return validMoves(board, move.from()).contains(move.to());
    }

    private List<Square> filterStandardMoves(Board board, Square from, List<List<Square>> paths) {
        return paths.stream()
                .map(path -> filterStandardPath(path, board, from))
                .flatMap(List::stream)
                .toList();
    }

    private List<Square> filterPawnMoves(Board board, Square from, List<List<Square>> paths, Square enPassantSquare) {
        return filterPawnPath(paths.stream().flatMap(List::stream).toList(), board, from, enPassantSquare);
    }

    private List<Square> filterStandardPath(List<Square> path, Board board, Square from) {
        List<Square> emptySquares = path.stream()
                .takeWhile(p -> board.pieceAt(p) == null)
                .toList();
        List<Square> captureSquares = path.stream()
                .dropWhile(p -> board.pieceAt(p) == null)
                .limit(1)
                .filter(s -> board.pieceAt(s).color() != board.pieceAt(from).color())
                .toList();
        return mergeMoves(emptySquares, captureSquares);
    }

    private List<Square> filterPawnPath(List<Square> path, Board board, Square from, Square enPassantSquare) {
        Color myColor = board.pieceAt(from).color();
        int maxForward = isInitialPawnRank(board, from) ? 2 : 1;

        List<Square> forward = path.stream()
                .filter(s -> s.file() == from.file())
                .limit(maxForward)
                .takeWhile(s -> board.pieceAt(s) == null)
                .toList();

        List<Square> captures = path.stream()
                .filter(s -> s.file() != from.file())
                .filter(s -> isEnemyAt(board, s, myColor) || s.equals(enPassantSquare))
                .toList();

        return mergeMoves(forward, captures);
    }

    private boolean isEnemyAt(Board board, Square square, Color myColor) {
        Piece target = board.pieceAt(square);
        return target != null && target.color() != myColor;
    }

    private List<Square> mergeMoves(List<Square> emptySquares, List<Square> captureSquares) {
        return Stream.concat(emptySquares.stream(), captureSquares.stream()).toList();
    }

    private boolean isInitialPawnRank(Board board, Square from) {
        Color color = board.pieceAt(from).color();
        return (from.rank() == Rank.R2 && color == Color.White)
                || (from.rank() == Rank.R7 && color == Color.Black);
    }
}
