package software.ulpgc.chess.architecture.model.board;

public record Move(Square from, Square to, Piece promotion) {
    public Move(Square from, Square to) {
        this(from, to, null);
    }
}
