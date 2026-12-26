package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.User;

import java.util.Optional;

public interface TokenProvider {
    String generate(User user);
    Optional<String> verify(String token);
}
