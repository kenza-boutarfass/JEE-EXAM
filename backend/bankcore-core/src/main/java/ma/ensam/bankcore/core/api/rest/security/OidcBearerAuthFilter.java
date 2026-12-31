package ma.ensam.bankcore.core.api.rest.security;

import jakarta.annotation.Priority;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import ma.ensam.bankcore.core.application.security.JwtTokenValidator;
import ma.ensam.bankcore.core.dto.ApiErrorDto;

import java.io.StringReader;
import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyFactory;
import java.security.Principal;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Filtre d'authentification et d'autorisation OIDC Bearer JWT (S-01, S-02, S-06).
 * Activé lorsque {@code BANKCORE_OIDC_ENABLED=true} :
 * - valide la signature RS256 via JWKS Keycloak, l'expiration et l'émetteur ;
 * - renvoie 401 si le jeton est absent, expiré ou invalide ;
 * - évalue {@link RolesAllowed} côté serveur et renvoie 403 si le rôle est insuffisant.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class OidcBearerAuthFilter implements ContainerRequestFilter {
    private static final Logger LOGGER = Logger.getLogger(OidcBearerAuthFilter.class.getName());
    private static final Map<String, PublicKey> JWKS_CACHE = new ConcurrentHashMap<>();

    @Context
    private ResourceInfo resourceInfo;

    private final boolean enabled;
    private final String jwksUrl;
    private final Set<String> acceptedIssuers;
    private final String expectedAudience;
    private final Clock clock;

    public OidcBearerAuthFilter() {
        this.enabled = "true".equalsIgnoreCase(System.getenv("BANKCORE_OIDC_ENABLED"));
        this.jwksUrl = envOrDefault(
                "BANKCORE_OIDC_JWKS_URL",
                "http://keycloak:8080/realms/bankcore/protocol/openid-connect/certs"
        );
        String issuersEnv = envOrDefault(
                "BANKCORE_OIDC_ISSUERS",
                "http://localhost:8081/realms/bankcore,http://keycloak:8080/realms/bankcore"
        );
        this.acceptedIssuers = Set.copyOf(Arrays.stream(issuersEnv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList());
        this.expectedAudience = envOrDefault("BANKCORE_OIDC_AUDIENCE", "account");
        this.clock = Clock.systemUTC();
    }

    @Override
    public void filter(ContainerRequestContext requestContext) {
        if (!enabled) {
            return;
        }
        if (isPermitAll()) {
            return;
        }

        String authHeader = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            abort(requestContext, Response.Status.UNAUTHORIZED, "UNAUTHORIZED", "Missing Bearer token");
            return;
        }

        String token = authHeader.substring("Bearer ".length()).trim();
        JwtTokenValidator.ValidatedJwt validated;
        try {
            validated = validateAgainstKeycloakJwks(token);
        } catch (SecurityException ex) {
            abort(requestContext, Response.Status.UNAUTHORIZED, "INVALID_TOKEN", ex.getMessage());
            return;
        }

        boolean isSecure = requestContext.getSecurityContext() != null
                && requestContext.getSecurityContext().isSecure();
        SecurityContext jwtSecurityContext = new SecurityContext() {
            @Override
            public Principal getUserPrincipal() {
                return validated::username;
            }

            @Override
            public boolean isUserInRole(String role) {
                return validated.roles().contains(role);
            }

            @Override
            public boolean isSecure() {
                return isSecure;
            }

            @Override
            public String getAuthenticationScheme() {
                return "Bearer";
            }
        };
        requestContext.setSecurityContext(jwtSecurityContext);

        RolesAllowed rolesAllowed = resolveRolesAllowed();
        if (rolesAllowed != null && rolesAllowed.value().length > 0) {
            boolean permitted = Arrays.stream(rolesAllowed.value())
                    .anyMatch(jwtSecurityContext::isUserInRole);
            if (!permitted) {
                abort(
                        requestContext,
                        Response.Status.FORBIDDEN,
                        "FORBIDDEN",
                        "User '" + validated.username() + "' does not have a required role"
                );
            }
        }
    }

    private JwtTokenValidator.ValidatedJwt validateAgainstKeycloakJwks(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new SecurityException("Malformed JWT");
        }
        JsonObject header = parseJson(parts[0]);
        JsonObject payload = parseJson(parts[1]);
        String kid = header.getString("kid", "");
        String issuer = payload.getString("iss", "");
        if (!acceptedIssuers.contains(issuer)) {
            throw new SecurityException("Untrusted JWT issuer: " + issuer);
        }

        PublicKey key = resolveKey(kid);
        if (key == null) {
            throw new SecurityException("Unknown signing key (kid=" + kid + ")");
        }
        // Keycloak access tokens include "aud" (e.g. "account" or clientId) or "azp"
        String audienceToCheck = payload.containsKey("aud") ? expectedAudience : payload.getString("azp", "");
        JwtTokenValidator validator = JwtTokenValidator.forRsa(issuer, audienceToCheck, key, clock);
        return validator.validate(token);
    }

    private PublicKey resolveKey(String kid) {
        PublicKey cached = JWKS_CACHE.get(kid);
        if (cached != null) {
            return cached;
        }
        refreshJwks();
        return JWKS_CACHE.get(kid);
    }

    private synchronized void refreshJwks() {
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(jwksUrl))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                LOGGER.warning("JWKS fetch failed with HTTP " + response.statusCode());
                return;
            }
            try (JsonReader reader = Json.createReader(new StringReader(response.body()))) {
                JsonArray keys = reader.readObject().getJsonArray("keys");
                KeyFactory rsaFactory = KeyFactory.getInstance("RSA");
                for (var value : keys) {
                    JsonObject jwk = value.asJsonObject();
                    if ("RSA".equals(jwk.getString("kty", "")) && "sig".equals(jwk.getString("use", "sig"))) {
                        String kid = jwk.getString("kid", "");
                        BigInteger n = new BigInteger(1, Base64.getUrlDecoder().decode(jwk.getString("n")));
                        BigInteger e = new BigInteger(1, Base64.getUrlDecoder().decode(jwk.getString("e")));
                        PublicKey pub = rsaFactory.generatePublic(new RSAPublicKeySpec(n, e));
                        JWKS_CACHE.put(kid, pub);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to refresh JWKS from " + jwksUrl, e);
        }
    }

    private boolean isPermitAll() {
        if (resourceInfo == null) {
            return false;
        }
        if (resourceInfo.getResourceMethod() != null
                && resourceInfo.getResourceMethod().isAnnotationPresent(PermitAll.class)) {
            return true;
        }
        return resourceInfo.getResourceClass() != null
                && resourceInfo.getResourceClass().isAnnotationPresent(PermitAll.class);
    }

    private RolesAllowed resolveRolesAllowed() {
        if (resourceInfo == null) {
            return null;
        }
        if (resourceInfo.getResourceMethod() != null
                && resourceInfo.getResourceMethod().isAnnotationPresent(RolesAllowed.class)) {
            return resourceInfo.getResourceMethod().getAnnotation(RolesAllowed.class);
        }
        if (resourceInfo.getResourceClass() != null
                && resourceInfo.getResourceClass().isAnnotationPresent(RolesAllowed.class)) {
            return resourceInfo.getResourceClass().getAnnotation(RolesAllowed.class);
        }
        return null;
    }

    private static JsonObject parseJson(String base64UrlPart) {
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(base64UrlPart);
            try (JsonReader reader = Json.createReader(new StringReader(new String(decoded)))) {
                return reader.readObject();
            }
        } catch (Exception e) {
            throw new SecurityException("Malformed JWT JSON segment", e);
        }
    }

    private static void abort(ContainerRequestContext ctx, Response.Status status, String code, String message) {
        ctx.abortWith(Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ApiErrorDto(code, message))
                .build());
    }

    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
