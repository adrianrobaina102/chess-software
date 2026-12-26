package software.ulpgc.chess.architecture.model.board;

import java.util.HashMap;
import java.util.Map;

public class BoardBuilder {
    private final Map<Square, Piece> pieces = new HashMap<>();

    public BoardBuilder put(Square square, Piece piece) {
        this.pieces.put(square, piece);
        return this;
    }

    public BoardBuilder put(String notation, Piece piece) {
        return put(Square.at(notation), piece);
    }

    public BoardBuilder pieces(Map<Square, Piece> pieces) {
        this.pieces.putAll(pieces);
        return this;
    }

    public Board build() {
        return new Board(pieces);
    }
}
