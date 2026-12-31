package ma.ensam.bankcore.core.application.security;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import ma.ensam.bankcore.core.api.rest.security.ApiSecurityHeadersFilter;
import ma.ensam.bankcore.core.application.AsyncNotificationServiceBean;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests de sécurité S-01, S-03, S-05 et S-12 :
 * validation JWT RS256 (signature, expiration, issuer, audience, rôles),
 * politique mot de passe >= 12 caractères + verrouillage après 5 échecs,
 * et en-têtes HTTP de sécurité API.
 */
class SecurityS01ToS12Test {
    private static final Instant NOW = Instant.parse("2026-07-10T12:00:00Z");
    private static final String ISSUER = "http://keycloak:8080/realms/bankcore";
    private static final String AUDIENCE = "bankcore-core";

    @Test
    void validRs256JwtIsAcceptedAndRolesAreExtracted() throws Exception {
        KeyPair keyPair = generateRsaKeyPair();
        JwtTokenValidator validator = JwtTokenValidator.forRsa(
                ISSUER, AUDIENCE, keyPair.getPublic(), Clock.fixed(NOW, ZoneOffset.UTC)
        );
        String jwt = signRs256(
                "{\"alg\":\"RS256\",\"typ\":\"JWT\"}",
                "{\"sub\":\"u-1\",\"preferred_username\":\"director1\",\"iss\":\"" + ISSUER
                        + "\",\"aud\":\"" + AUDIENCE + "\",\"exp\":" + NOW.plusSeconds(300).getEpochSecond()
                        + ",\"realm_access\":{\"roles\":[\"DIRECTEUR_AGENCE\",\"BANKCORE_API_USER\"]}}",
                keyPair
        );

        JwtTokenValidator.ValidatedJwt validated = validator.validate(jwt);
        assertEquals("director1", validated.username());
        assertTrue(validated.roles().contains("DIRECTEUR_AGENCE"));
        assertTrue(validated.roles().contains("BANKCORE_API_USER"));
    }

    @Test
    void expiredTamperedOrWrongAudienceJwtIsRejected() throws Exception {
        KeyPair keyPair = generateRsaKeyPair();
        KeyPair otherKeyPair = generateRsaKeyPair();
        JwtTokenValidator validator = JwtTokenValidator.forRsa(
                ISSUER, AUDIENCE, keyPair.getPublic(), Clock.fixed(NOW, ZoneOffset.UTC)
        );

        // Jeton expiré
        String expired = signRs256(
                "{\"alg\":\"RS256\",\"typ\":\"JWT\"}",
                "{\"sub\":\"u-1\",\"iss\":\"" + ISSUER + "\",\"aud\":\"" + AUDIENCE
                        + "\",\"exp\":" + NOW.minusSeconds(10).getEpochSecond() + "}",
                keyPair
        );
        assertThrows(SecurityException.class, () -> validator.validate(expired));

        // Mauvaise audience
        String wrongAud = signRs256(
                "{\"alg\":\"RS256\",\"typ\":\"JWT\"}",
                "{\"sub\":\"u-1\",\"iss\":\"" + ISSUER + "\",\"aud\":\"other-service\",\"exp\":"
                        + NOW.plusSeconds(300).getEpochSecond() + "}",
                keyPair
        );
        assertThrows(SecurityException.class, () -> validator.validate(wrongAud));

        // Signature falsifiée (autre clé)
        String badSig = signRs256(
                "{\"alg\":\"RS256\",\"typ\":\"JWT\"}",
                "{\"sub\":\"u-1\",\"iss\":\"" + ISSUER + "\",\"aud\":\"" + AUDIENCE + "\",\"exp\":"
                        + NOW.plusSeconds(300).getEpochSecond() + "}",
                otherKeyPair
        );
        assertThrows(SecurityException.class, () -> validator.validate(badSig));
    }

    @Test
    void passwordPolicyEnforcesTwelveCharsAndFiveAttemptLockout() {
        assertThrows(IllegalArgumentException.class, () -> PasswordPolicy.validatePasswordStrength("Short1!"));
        assertThrows(IllegalArgumentException.class, () -> PasswordPolicy.validatePasswordStrength("alllowercase12!"));
        PasswordPolicy.validatePasswordStrength("BankCore#2026!");

        PasswordPolicy policy = new PasswordPolicy();
        for (int i = 1; i <= 4; i++) {
            policy.recordFailure("alice");
            assertFalse(policy.isLocked("alice"));
        }
        policy.recordFailure("alice");
        assertTrue(policy.isLocked("alice"));
    }

    @Test
    void apiSecurityHeadersFilterAddsCspNosniffFrameDenyAndHsts() {
        ApiSecurityHeadersFilter filter = new ApiSecurityHeadersFilter();
        ContainerRequestContext req = mock(ContainerRequestContext.class);
        ContainerResponseContext res = mock(ContainerResponseContext.class);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        when(res.getHeaders()).thenReturn(headers);

        filter.filter(req);
        filter.filter(req, res);

        assertEquals(ApiSecurityHeadersFilter.CSP_HEADER_VALUE, headers.getFirst("Content-Security-Policy"));
        assertEquals("nosniff", headers.getFirst("X-Content-Type-Options"));
        assertEquals("DENY", headers.getFirst("X-Frame-Options"));
        assertEquals("max-age=31536000; includeSubDomains", headers.getFirst("Strict-Transport-Security"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void serviceTokenClientFetchesClientCredentialsTokenAndAsyncDispatchPublishes() throws Exception {
        HttpClient httpClient = mock(HttpClient.class);
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("{\"access_token\":\"svc-jwt-token\",\"token_type\":\"Bearer\"}");
        when(httpClient.send(org.mockito.ArgumentMatchers.any(HttpRequest.class),
                org.mockito.ArgumentMatchers.any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        ServiceTokenClient client = new ServiceTokenClient(
                "http://keycloak:8080/realms/bankcore/protocol/openid-connect/token",
                "bankcore-core",
                "secret",
                httpClient
        );
        assertEquals("svc-jwt-token", client.fetchAccessToken());

        List<TransferEventDto> captured = new ArrayList<>();
        AsyncNotificationServiceBean asyncBean = new AsyncNotificationServiceBean(captured::add);
        TransferEventDto evt = new TransferEventDto("1", "10", "20", new BigDecimal("100.00"), "EXECUTED");
        assertTrue(asyncBean.dispatchAsync(evt).get());
        assertEquals(1, captured.size());
    }

    private static KeyPair generateRsaKeyPair() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        return gen.generateKeyPair();
    }

    private static String signRs256(String headerJson, String payloadJson, KeyPair keyPair) throws Exception {
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        String header = encoder.encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
        String payload = encoder.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String input = header + "." + payload;

        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(keyPair.getPrivate());
        sig.update(input.getBytes(StandardCharsets.US_ASCII));
        String signature = encoder.encodeToString(sig.sign());
        return input + "." + signature;
    }
}
