package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.User;

import java.util.Optional;

public interface UserStore extends AutoCloseable {
    void save(User user);
    Optional<User> findByUsername(String username);
}
