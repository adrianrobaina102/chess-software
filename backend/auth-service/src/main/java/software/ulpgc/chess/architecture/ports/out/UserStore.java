package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.User;

import java.sql.SQLException;
import java.util.Optional;

public interface UserStore extends AutoCloseable{
    void save(User user) throws SQLException;
    Optional<User> findByUsername(String username);
}
