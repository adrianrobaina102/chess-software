package software.ulpgc.chess.infrastructure.adapters.out.security;

import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.TokenProvider;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

public class HmacTokenProvider implements TokenProvider {
    private static final String ALGORITHM = "HmacSHA256";
    private final byte[] secretKey;
    private final long ttlSeconds;

    public HmacTokenProvider(String secret, long ttlSeconds) {
        this.secretKey = secret.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = ttlSeconds;
    }

    @Override
    public String generate(User user) {
        long expiresAt = Instant.now().getEpochSecond() + ttlSeconds;
        String rawPayload = user.idUser() + ":" + expiresAt;
        String encodedPayload = base64UrlEncode(rawPayload.getBytes(StandardCharsets.UTF_8));
        String signature = sign(encodedPayload);
        return encodedPayload + "." + signature;
    }

    @Override
    public Optional<String> verify(String token) {
        if (token == null || !token.contains(".")) return Optional.empty();

        String[] parts = token.split("\\.");
        if (parts.length != 2) return Optional.empty();

        String encodedPayload = parts[0];
        String providedSignature = parts[1];
        String expectedSignature = sign(encodedPayload);

        if (!MessageDigest.isEqual(
                providedSignature.getBytes(StandardCharsets.UTF_8),
                expectedSignature.getBytes(StandardCharsets.UTF_8))) {
            return Optional.empty();
        }

        try {
            String rawPayload = new String(Base64.getUrlDecoder().decode(encodedPayload), StandardCharsets.UTF_8);
            String[] payloadParts = rawPayload.split(":");
            if (payloadParts.length != 2) return Optional.empty();

            long expiresAt = Long.parseLong(payloadParts[1]);
            if (Instant.now().getEpochSecond() > expiresAt) {
                return Optional.empty();
            }

            return Optional.of(payloadParts[0]);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secretKey, ALGORITHM));
            byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return base64UrlEncode(rawHmac);
        } catch (Exception e) {
            throw new IllegalStateException("Error signing token", e);
        }
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
