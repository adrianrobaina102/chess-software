package software.ulpgc.chess.infrastructure.adapters.out.security;

import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.out.TokenProvider;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

public class HmacTokenProvider implements TokenProvider {
    private final HmacSigner signer;
    private final long ttlSeconds;

    public HmacTokenProvider(String secret, long ttlSeconds) {
        this.signer = new HmacSigner(secret);
        this.ttlSeconds = ttlSeconds;
    }

    @Override
    public String generate(User user) {
        long expiresAt = Instant.now().getEpochSecond() + ttlSeconds;
        String rawPayload = user.idUser() + ":" + expiresAt;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(rawPayload.getBytes(StandardCharsets.UTF_8));
        return encodedPayload + "." + signer.sign(encodedPayload);
    }

    @Override
    public Optional<String> verify(String token) {
        if (token == null || !token.contains(".")) return Optional.empty();
        String[] parts = token.split("\\.");
        if (parts.length != 2 || !signer.verify(parts[0], parts[1])) return Optional.empty();
        try {
            String rawPayload = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String[] payloadParts = rawPayload.split(":");
            if (payloadParts.length != 2) return Optional.empty();
            long expiresAt = Long.parseLong(payloadParts[1]);
            return Instant.now().getEpochSecond() > expiresAt ? Optional.empty() : Optional.of(payloadParts[0]);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
