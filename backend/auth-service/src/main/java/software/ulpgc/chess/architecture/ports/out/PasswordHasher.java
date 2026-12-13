package software.ulpgc.chess.architecture.ports.out;

public interface PasswordHasher {
    String hash(String rawPassword);
    boolean matches(String rawPassword, String hashed);
}
