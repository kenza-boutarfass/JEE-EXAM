package ma.ensam.bankcore.notification;

import java.time.Instant;

public record NotificationRecord(
        String eventId,
        String correlationId,
        String eventType,
        String clientId,
        String transferId,
        String summary,
        Instant processedAt
) {
}
