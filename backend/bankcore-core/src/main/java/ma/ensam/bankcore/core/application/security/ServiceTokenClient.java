package ma.ensam.bankcore.core.application.security;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;

import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

/**
 * Client OAuth2 {@code client_credentials} (S-04) permettant au cœur Jakarta EE
 * d'obtenir un jeton technique auprès de Keycloak pour appeler {@code notification-service}.
 */
public class ServiceTokenClient {
    private final String tokenEndpoint;
    private final String clientId;
    private final String clientSecret;
    private final HttpClient httpClient;

    public ServiceTokenClient(String tokenEndpoint, String clientId, String clientSecret) {
        this(tokenEndpoint, clientId, clientSecret,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
    }

    ServiceTokenClient(String tokenEndpoint, String clientId, String clientSecret, HttpClient httpClient) {
        this.tokenEndpoint = Objects.requireNonNull(tokenEndpoint, "tokenEndpoint is required");
        this.clientId = Objects.requireNonNull(clientId, "clientId is required");
        this.clientSecret = Objects.requireNonNull(clientSecret, "clientSecret is required");
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient is required");
    }

    public String fetchAccessToken() {
        String form = "grant_type=client_credentials"
                + "&client_id=" + encode(clientId)
                + "&client_secret=" + encode(clientSecret);
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(tokenEndpoint))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(form))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new SecurityException("Keycloak client_credentials failed with HTTP " + response.statusCode());
            }
            try (JsonReader reader = Json.createReader(new StringReader(response.body()))) {
                JsonObject json = reader.readObject();
                String token = json.getString("access_token", "");
                if (token.isBlank()) {
                    throw new SecurityException("Keycloak response did not contain access_token");
                }
                return token;
            }
        } catch (SecurityException e) {
            throw e;
        } catch (Exception e) {
            throw new SecurityException("Failed to fetch service token from Keycloak", e);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
