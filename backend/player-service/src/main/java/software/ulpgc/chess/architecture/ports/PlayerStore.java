package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Player;

import java.util.Optional;

public interface PlayerStore extends AutoCloseable {
    void save(Player player);
    Optional<Player> findById(String idPlayer);
    Optional<Player> findByUserId(String idUser);
}
