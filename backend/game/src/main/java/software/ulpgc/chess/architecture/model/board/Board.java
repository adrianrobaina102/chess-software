package software.ulpgc.chess.architecture.model.board;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import static software.ulpgc.chess.architecture.model.board.Square.*;
import static software.ulpgc.chess.architecture.model.board.Piece.*;
public final class Board {
    private final Map<Square, Piece> pieces;
    public Board(Map<Square, Piece> pieces) {
        this.pieces = Map.copyOf(pieces);
    }
    public static BoardBuilder builder() {
        return new BoardBuilder();
    }
    public static Board initial() {
        return new Board(StandardBoardSetup.initialPieces());
    }
    public Board move(Square from, Square to){
        return move(from, to, null);
    }
    public Board move(Square from, Square to, Piece promote){
        if (!pieces.containsKey(from)){return this;}
        Map<Square, Piece> newMap = new HashMap<>(this.pieces);
        Piece moved = promoteIfNeeded(newMap.remove(from), to, promote);
        newMap.put(to, moved);
        return new Board(newMap);
    }
    private Piece promoteIfNeeded(Piece piece, Square to, Piece promote){
        if (piece == WhitePawn && to.rank() == Rank.R8) {return promote != null? promote : WhiteQueen;}
        if (piece == BlackPawn && to.rank() == Rank.R1) {return promote != null? promote : BlackQueen;}
        return piece;
    }
    public Board move(Move move){
        return move(move.from(), move.to(), move.promotion());
    }
    public Board remove(Square square) {
        if (!pieces.containsKey(square)) { return this; }
        Map<Square, Piece> newMap = new HashMap<>(this.pieces);
        newMap.remove(square);
        return new Board(newMap);
    }
    public Piece pieceAt(File file, Rank rank) {
        return pieceAt(new Square(file, rank));
    }

    public Piece pieceAt(String notation) {
        return pieceAt(at(notation));
    }

    public Piece pieceAt(Square square) {
        return pieces.get(square);
    }

    public Map<Square, Piece> pieces() {
        return pieces;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Board) obj;
        return Objects.equals(this.pieces, that.pieces);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pieces);
    }

    @Override
    public String toString() {
        return "Board[" +
                "pieces=" + pieces + ']';
    }


}
