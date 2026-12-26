package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.*;

import java.util.Map;

public record GamePosition (Board board, State state) {
    private static final Map<Move, Move> CASTLING_ROOK_MOVES = Map.of(
            new Move(Square.at("e1"), Square.at("g1")), new Move(Square.at("h1"), Square.at("f1")),
            new Move(Square.at("e1"), Square.at("c1")), new Move(Square.at("a1"), Square.at("d1")),
            new Move(Square.at("e8"), Square.at("g8")), new Move(Square.at("h8"), Square.at("f8")),
            new Move(Square.at("e8"), Square.at("c8")), new Move(Square.at("a8"), Square.at("d8"))
    );
    public static  GamePosition initial(){
        return new GamePosition(Board.initial(), State.init());
    }
    public GamePosition move(Move move) {
        return new GamePosition(nextBoardFor(move), nextStateFor(move));
    }

    private Board nextBoardFor(Move move) {
        Board nextBoard = board.move(move);
        if (isCastling(move)) return moveCastlingRook(nextBoard, move);
        if (isEnPassantCapture(move)) return nextBoard.remove(new Square(move.to().file(), move.from().rank()));
        return nextBoard;
    }

    private State nextStateFor(Move move) {
        State baseNext = state.nextTurn(move, isPawnMoveOrCapture(move));
        return new State(baseNext.side(), baseNext.castlingRights(), computeEnPassantTarget(move), baseNext.halfmoveClock(), baseNext.fullmoveNumber());
    }

    private boolean isPawnMoveOrCapture(Move move) {
        Piece moving = board.pieceAt(move.from());
        return (moving != null && moving.isPawn()) || board.pieceAt(move.to()) != null || isEnPassantCapture(move);
    }

    private boolean isEnPassantCapture(Move move) {
        Piece piece = board.pieceAt(move.from());
        return piece != null && piece.isPawn() && move.to().equals(state.enPassantSquare());
    }

    private Square computeEnPassantTarget(Move move) {
        Piece piece = board.pieceAt(move.from());
        if (piece == null || !piece.isPawn()) return null;
        int diff = move.to().rank().ordinal() - move.from().rank().ordinal();
        if (Math.abs(diff) != 2) return null;
        int middleRankIndex = (move.from().rank().ordinal() + move.to().rank().ordinal()) / 2;
        return new Square(move.from().file(), Rank.values()[middleRankIndex]);
    }

    private Board moveCastlingRook(Board nextBoard, Move move) {
        return nextBoard.move(CASTLING_ROOK_MOVES.get(move));
    }

    private boolean isCastling(Move move) {
        Piece piece = board.pieceAt(move.from());
        return (piece == Piece.WhiteKing || piece == Piece.BlackKing)
                && CASTLING_ROOK_MOVES.containsKey(move);
    }
}
