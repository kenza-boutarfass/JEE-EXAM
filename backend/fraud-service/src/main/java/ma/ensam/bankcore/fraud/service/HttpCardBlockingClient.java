package ma.ensam.bankcore.fraud.service;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class HttpCardBlockingClient implements CardBlockingClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(HttpCardBlockingClient.class);

    private final RestClient restClient;

    public HttpCardBlockingClient(@Value("${bankcore.fraud.card-service-url:http://card-service:8084}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public boolean blockCardPreventively(Long cardId, String reason) {
        if (cardId == null) {
            return false;
        }
        try {
            restClient.patch()
                    .uri("/api/v1/cards/{cardId}/status", cardId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("status", "BLOCKED", "reason", reason))
                    .retrieve()
                    .toBodilessEntity();
            LOGGER.warn("Preventive card block applied on cardId={} reason={}", cardId, reason);
            return true;
        } catch (Exception ex) {
            LOGGER.error("Failed to call card-service for preventive block on cardId={}: {}", cardId, ex.getMessage());
            return false;
        }
    }
}
