package ma.ensam.bankcore.core.application.security;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonString;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Validateur JWT OIDC (S-01, S-03) vérifiant signature (RS256 ou HS256),
 * expiration ({@code exp}), émetteur ({@code iss}) et audience ({@code aud}).
 */
public final class JwtTokenValidator {
    private final String expectedIssuer;
    private final String expectedAudience;
    private final PublicKey rsaPublicKey;
    private final byte[] hmacSecret;
    private final Clock clock;

    private JwtTokenValidator(
            String expectedIssuer,
            String expectedAudience,
            PublicKey rsaPublicKey,
            byte[] hmacSecret,
            Clock clock
    ) {
        this.expectedIssuer = Objects.requireNonNull(expectedIssuer, "expectedIssuer is required");
        this.expectedAudience = Objects.requireNonNull(expectedAudience, "expectedAudience is required");
        this.rsaPublicKey = rsaPublicKey;
        this.hmacSecret = hmacSecret;
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    public static JwtTokenValidator forRsa(String issuer, String audience, PublicKey publicKey, Clock clock) {
        return new JwtTokenValidator(issuer, audience, Objects.requireNonNull(publicKey), null, clock);
    }

    public static JwtTokenValidator forHmac(String issuer, String audience, byte[] secret, Clock clock) {
        return new JwtTokenValidator(issuer, audience, null, Objects.requireNonNull(secret), clock);
    }

    public ValidatedJwt validate(String token) {
        if (token == null || token.isBlank()) {
            throw new SecurityException("Missing bearer token");
        }
        String[] parts = token.trim().split("\\.");
        if (parts.length != 3) {
            throw new SecurityException("Malformed JWT");
        }

        JsonObject header = parseJsonObject(base64UrlDecode(parts[0]));
        String alg = header.getString("alg", "");
        String signingInput = parts[0] + "." + parts[1];
        byte[] signatureBytes = base64UrlDecode(parts[2]);

        verifySignature(alg, signingInput, signatureBytes);

        JsonObject payload = parseJsonObject(base64UrlDecode(parts[1]));
        long nowSeconds = Instant.now(clock).getEpochSecond();
        if (!payload.containsKey("exp") || payload.getJsonNumber("exp").longValue() <= nowSeconds) {
            throw new SecurityException("JWT token is expired");
        }
        String issuer = payload.getString("iss", "");
        if (!expectedIssuer.equals(issuer)) {
            throw new SecurityException("Invalid JWT issuer: " + issuer);
        }
        if (!matchesAudience(payload, expectedAudience)) {
            throw new SecurityException("Invalid JWT audience");
        }

        String subject = payload.getString("preferred_username", payload.getString("sub", ""));
        if (subject.isBlank()) {
            throw new SecurityException("Missing JWT subject");
        }

        Set<String> roles = extractRoles(payload);
        return new ValidatedJwt(subject, roles, Instant.ofEpochSecond(payload.getJsonNumber("exp").longValue()));
    }

    private void verifySignature(String alg, String signingInput, byte[] signatureBytes) {
        try {
            if ("RS256".equals(alg)) {
                if (rsaPublicKey == null) {
                    throw new SecurityException("RS256 public key not configured");
                }
                Signature verifier = Signature.getInstance("SHA256withRSA");
                verifier.initVerify(rsaPublicKey);
                verifier.update(signingInput.getBytes(StandardCharsets.US_ASCII));
                if (!verifier.verify(signatureBytes)) {
                    throw new SecurityException("Invalid RS256 signature");
                }
                return;
            }
            if ("HS256".equals(alg)) {
                if (hmacSecret == null) {
                    throw new SecurityException("HS256 secret not configured");
                }
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(hmacSecret, "HmacSHA256"));
                byte[] expected = mac.doFinal(signingInput.getBytes(StandardCharsets.US_ASCII));
                if (!java.security.MessageDigest.isEqual(expected, signatureBytes)) {
                    throw new SecurityException("Invalid HS256 signature");
                }
                return;
            }
            throw new SecurityException("Unsupported JWT algorithm: " + alg);
        } catch (SecurityException e) {
            throw e;
        } catch (Exception e) {
            throw new SecurityException("JWT signature verification failed", e);
        }
    }

    private static boolean matchesAudience(JsonObject payload, String expectedAudience) {
        if (!payload.containsKey("aud")) {
            return false;
        }
        var audValue = payload.get("aud");
        if (audValue instanceof JsonString str) {
            return expectedAudience.equals(str.getString());
        }
        if (audValue instanceof JsonArray arr) {
            return arr.stream()
                    .filter(v -> v instanceof JsonString)
                    .map(v -> ((JsonString) v).getString())
                    .anyMatch(expectedAudience::equals);
        }
        return false;
    }

    private static Set<String> extractRoles(JsonObject payload) {
        Set<String> roles = new HashSet<>();
        if (payload.containsKey("realm_access") && payload.get("realm_access") instanceof JsonObject realmAccess) {
            if (realmAccess.containsKey("roles") && realmAccess.get("roles") instanceof JsonArray arr) {
                for (var item : arr) {
                    if (item instanceof JsonString s) {
                        roles.add(s.getString());
                    }
                }
            }
        }
        return Set.copyOf(roles);
    }

    private static byte[] base64UrlDecode(String part) {
        try {
            return Base64.getUrlDecoder().decode(part);
        } catch (IllegalArgumentException e) {
            throw new SecurityException("Invalid Base64URL encoding in JWT", e);
        }
    }

    private static JsonObject parseJsonObject(byte[] bytes) {
        try (JsonReader reader = Json.createReader(new StringReader(new String(bytes, StandardCharsets.UTF_8)))) {
            return reader.readObject();
        } catch (Exception e) {
            throw new SecurityException("Invalid JSON in JWT", e);
        }
    }

    public record ValidatedJwt(String username, Set<String> roles, Instant expiresAt) {
    }
}
