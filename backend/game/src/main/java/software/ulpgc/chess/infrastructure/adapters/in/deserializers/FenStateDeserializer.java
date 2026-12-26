package software.ulpgc.chess.infrastructure.adapters.in.deserializers;

import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.board.State;
import software.ulpgc.chess.architecture.ports.in.StateDeserializer;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

public class FenStateDeserializer implements StateDeserializer {

    @Override
    public State deserialize(String value) {
        return deserialize(getFenPart(value));
    }

    private State deserialize(String[] values) {
        return new State(
                values[1].equals("w") ? Color.White : Color.Black,
                parseCastlingRights(values[2]),
                values.length > 3 ? parseEnPassant(values[3]) : null,
                parseInt(values, 4, 0),
                parseInt(values, 5, 1)
        );
    }

    private int parseInt(String[] values, int index, int fallback) {
        return values.length > index ? Integer.parseInt(values[index]) : fallback;
    }

    private Set<CastlingRight> parseCastlingRights(String value) {
        if (value.equals("-")) return Set.of();
        Set<CastlingRight> castlingRights = new HashSet<>();
        for (char c : value.toCharArray()) castlingRights.add(CastlingRight.from(c));
        return castlingRights;
    }

    private String[] getFenPart(String fen) {
        return fen.split(" ");
    }
    private Square parseEnPassant(String token) {
        return "-".equals(token) ? null : new AlgebraicPositionDeserializer().deserialize(token);
    }
}
