package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.AuthSession;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.TokenProvider;
import software.ulpgc.chess.architecture.ports.out.UserRegisteredListener;
import software.ulpgc.chess.architecture.ports.out.UserStore;

import java.util.UUID;

public class RegisterUserOperation implements Operation<Credentials, Output<AuthSession>> {
    private final UserStore userStore;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;
    private final UserRegisteredListener userRegisteredListener;

    public RegisterUserOperation(UserStore userStore, PasswordHasher passwordHasher, TokenProvider tokenProvider, UserRegisteredListener userRegisteredListener) {
        this.userStore = userStore;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
        this.userRegisteredListener = userRegisteredListener;
    }

    @Override
    public Output<AuthSession> execute(Credentials input) {
        if (input == null || input.username() == null || input.username().isBlank()
                || input.password() == null || input.password().isBlank()) {
            return Output.badRequest("Username and password are required");
        }
        if (userStore.findByUsername(input.username()).isPresent()) {
            return Output.conflict("User already exists: " + input.username());
        }

        String idUser = UUID.randomUUID().toString();
        String hash = passwordHasher.hash(input.password());
        User user = new User(idUser, input.username(), hash);

        userRegisteredListener.onUserRegistered(user);
        return Output.created(new AuthSession(tokenProvider.generate(user), user.idUser(), user.username()));
    }
}
