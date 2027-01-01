package ma.ensam.bankcore.notification;

import java.time.Instant;

public record NotificationRecord(
        String eventId,
        String correlationId,
        String eventType,
        String clientId,
        String transferId,
        String summary,
        Instant processedAt,
        String channel,
        boolean read,
        Instant readAt
) {
    public NotificationRecord(
            String eventId,
            String correlationId,
            String eventType,
            String clientId,
            String transferId,
            String summary,
            Instant processedAt
    ) {
        this(eventId, correlationId, eventType, clientId, transferId, summary, processedAt, "EMAIL+SMS+WS", false, null);
    }

    public NotificationRecord markAsRead(Instant when) {
        return new NotificationRecord(
                eventId, correlationId, eventType, clientId, transferId, summary, processedAt, channel, true, when
        );
    }
}
