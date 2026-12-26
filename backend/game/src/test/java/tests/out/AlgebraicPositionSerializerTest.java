package tests.out;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.AlgebraicPositionSerializer;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AlgebraicPositionSerializerTest {

    @Test
    public void should_serialize_lower_bound_position() {
        AlgebraicPositionSerializer serializer = new AlgebraicPositionSerializer();
        String notation = serializer.serialize(new Square(File.A, Rank.R1));

        assertEquals("a1", notation);
    }

    @Test
    public void should_serialize_upper_bound_position() {
        AlgebraicPositionSerializer serializer = new AlgebraicPositionSerializer();
        String notation = serializer.serialize(new Square(File.H, Rank.R8));

        assertEquals("h8", notation);
    }

    @Test
    public void should_serialize_center_position() {
        AlgebraicPositionSerializer serializer = new AlgebraicPositionSerializer();
        String notation = serializer.serialize(new Square(File.E, Rank.R4));

        assertEquals("e4", notation);
    }
}
