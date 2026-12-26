package software.ulpgc.chess.architecture.ports.out.persistence;

import software.ulpgc.chess.architecture.model.GamePosition;

import java.util.List;
import java.util.Optional;

public interface GameStore extends AutoCloseable {
    void save(String id, GamePosition position);
    Optional<GamePosition> load(String id);
    default void appendMove(String id, String uciMove) {}
    default List<String> loadMoves(String id) { return List.of(); }
    default void close() {}
}
