package ma.ensam.bankcore.portal.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Client HTTP de portal-web vers l'API REST de bankcore-core avec propagation du jeton Bearer OIDC.
 */
public final class CoreApiClient {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private CoreApiClient() {
    }

    public static String baseUrl() {
        String env = System.getenv("BANKCORE_CORE_API_URL");
        return env == null || env.isBlank() ? "http://bankcore-core:8080/api/v1" : env.trim();
    }

    public static ApiCallResult get(String path, String bearerToken) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl() + path))
                    .timeout(Duration.ofSeconds(10))
                    .GET();
            if (bearerToken != null && !bearerToken.isBlank()) {
                builder.header("Authorization", "Bearer " + bearerToken);
            }
            HttpResponse<String> response = HTTP.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return new ApiCallResult(response.statusCode(), response.body());
        } catch (Exception e) {
            return new ApiCallResult(502, "Backend unreachable: " + e.getMessage());
        }
    }

    public static ApiCallResult postJson(String path, String jsonBody, String bearerToken) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl() + path))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody));
            if (bearerToken != null && !bearerToken.isBlank()) {
                builder.header("Authorization", "Bearer " + bearerToken);
            }
            HttpResponse<String> response = HTTP.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return new ApiCallResult(response.statusCode(), response.body());
        } catch (Exception e) {
            return new ApiCallResult(502, "Backend unreachable: " + e.getMessage());
        }
    }

    public record ApiCallResult(int statusCode, String body) {
    }
}
