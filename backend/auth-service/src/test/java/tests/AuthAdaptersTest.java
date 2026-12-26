package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.TokenProvider;
import software.ulpgc.chess.infrastructure.adapters.out.security.HmacTokenProvider;
import software.ulpgc.chess.infrastructure.adapters.out.security.Sha256PasswordHasher;

import static org.assertj.core.api.Assertions.assertThat;

public class AuthAdaptersTest {

    @Test
    @DisplayName("Sha256PasswordHasher debe generar hash distinto al texto plano y verificarlo")
    void shouldHashAndMatchPassword() {
        PasswordHasher hasher = new Sha256PasswordHasher();

        String hash = hasher.hash("mi-clave-123");

        assertThat(hash).isNotEqualTo("mi-clave-123");
        assertThat(hasher.matches("mi-clave-123", hash)).isTrue();
        assertThat(hasher.matches("otra-clave", hash)).isFalse();
    }

    @Test
    @DisplayName("HmacTokenProvider debe generar y verificar tokens válidos y rechazar alterados")
    void shouldGenerateAndVerifyToken() {
        TokenProvider provider = new HmacTokenProvider("secret-key", 60_000L);
        User user = new User("u-1", "adrian", "hash");

        String token = provider.generate(user);

        assertThat(provider.verify(token)).contains("u-1");
        assertThat(provider.verify(token + "tampered")).isEmpty();
    }
}
