package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.AuthSession;
import software.ulpgc.chess.architecture.model.Credentials;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.TokenProvider;
import software.ulpgc.chess.architecture.ports.out.UserStore;

import java.util.Optional;

public class AuthenticateUserOperation implements Operation<Credentials, Output<AuthSession>> {
    private final UserStore userStore;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;

    public AuthenticateUserOperation(UserStore userStore, PasswordHasher passwordHasher, TokenProvider tokenProvider) {
        this.userStore = userStore;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public Output<AuthSession> execute(Credentials input) {
        if (input == null || input.username() == null || input.username().isBlank()
                || input.password() == null || input.password().isBlank()) {
            return Output.badRequest("Username and password are required");
        }

        Optional<User> byUsername = userStore.findByUsername(input.username());
        if (byUsername.isEmpty()) {
            return Output.unauthorized("Invalid credentials");
        }

        User user = byUsername.get();
        if (!passwordHasher.matches(input.password(), user.passwordHash())) {
            return Output.unauthorized("Invalid credentials");
        }
        return Output.ok(new AuthSession(tokenProvider.generate(user), user.idUser(), user.username()));
    }
}
