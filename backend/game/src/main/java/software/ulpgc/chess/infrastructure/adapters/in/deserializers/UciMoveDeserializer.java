package software.ulpgc.chess.infrastructure.adapters.in.deserializers;

import software.ulpgc.chess.architecture.model.board.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.ports.in.MoveDeserializer;

public class UciMoveDeserializer implements MoveDeserializer {
    @Override
    public Move deserialize(String serializedMove) {
        return deserialize(from(serializedMove), to(serializedMove), promote(serializedMove));
    }

    private Move deserialize(String from, String to, String promote) {
        AlgebraicPositionDeserializer positionDeserializer = new AlgebraicPositionDeserializer();
        return promote.isEmpty() ?
                new Move(positionDeserializer.deserialize(from), positionDeserializer.deserialize(to)) :
                new Move(positionDeserializer.deserialize(from), positionDeserializer.deserialize(to), Piece.getPiece(Character.toUpperCase(promote.charAt(0))));
    }

    private String from(String serializedMove) {
        return serializedMove.substring(0, 2);
    }

    private String to(String serializedMove) {
        return serializedMove.substring(2, 4);
    }

    private String promote(String serializedMove) { return serializedMove.length() == 5 ? serializedMove.substring(4, 5) : ""; }
}
