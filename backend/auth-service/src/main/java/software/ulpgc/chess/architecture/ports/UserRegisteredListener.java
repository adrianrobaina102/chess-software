package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.User;

public interface UserRegisteredListener {
    void onUserRegistered(User user);
}
