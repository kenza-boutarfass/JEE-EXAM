package ma.ensam.bankcore.notification;

import jakarta.ejb.ConcurrencyManagement;
import jakarta.ejb.ConcurrencyManagementType;
import jakarta.ejb.Singleton;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;

import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Traitement idempotent des événements JMS dans notification-service.
 * Déduplique strictement sur {@code eventId} pour résister aux redélivrances
 * et aux redémarrages sans double notification client.
 */
@Singleton
@ConcurrencyManagement(ConcurrencyManagementType.BEAN)
public class NotificationProcessor {
    private static final Logger LOGGER = Logger.getLogger(NotificationProcessor.class.getName());

    private final ConcurrentHashMap<String, NotificationRecord> processedEvents = new ConcurrentHashMap<>();
    private final Clock clock;

    public NotificationProcessor() {
        this(Clock.systemUTC());
    }

    NotificationProcessor(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    /**
     * Traite un événement métier de façon idempotente.
     *
     * @return {@code true} si la notification a été produite,
     *         {@code false} si l'événement était déjà traité (doublon ignoré).
     * @throws IllegalArgumentException si le contrat d'événement est invalide (permet le routage vers DLQ)
     */
    public boolean process(TransferEventDto event, String jmsCorrelationId) {
        if (event == null) {
            throw new IllegalArgumentException("TransferEventDto payload must not be null");
        }
        if (event.getEventId() == null || event.getEventId().isBlank()) {
            throw new IllegalArgumentException("eventId is required for idempotent processing");
        }
        if (event.getEventType() == null || event.getEventType().isBlank()) {
            throw new IllegalArgumentException("eventType is required");
        }
        if (!TransferEventDto.CURRENT_SCHEMA_VERSION.equals(event.getSchemaVersion())) {
            throw new IllegalArgumentException("Unsupported event schemaVersion: " + event.getSchemaVersion());
        }

        String correlationId = (jmsCorrelationId != null && !jmsCorrelationId.isBlank())
                ? jmsCorrelationId
                : event.getCorrelationId();

        String summary = formatNotification(event);
        NotificationRecord candidate = new NotificationRecord(
                event.getEventId(),
                correlationId,
                event.getEventType(),
                event.getClientId(),
                event.getTransferId(),
                summary,
                Instant.now(clock)
        );

        NotificationRecord existing = processedEvents.putIfAbsent(event.getEventId(), candidate);
        if (existing != null) {
            LOGGER.info("[corr=" + correlationId + "] Doublon JMS ignoré (idempotence) : eventId="
                    + event.getEventId());
            return false;
        }

        LOGGER.info("[corr=" + correlationId + "] Notification simulée envoyée : " + summary);
        return true;
    }

    public Collection<NotificationRecord> processedNotifications() {
        return Collections.unmodifiableCollection(processedEvents.values());
    }

    public boolean hasProcessed(String eventId) {
        return processedEvents.containsKey(eventId);
    }

    private static String formatNotification(TransferEventDto event) {
        String amountInfo = event.getAmount() == null
                ? ""
                : " (" + event.getAmount().toPlainString() + " "
                        + (event.getCurrency() == null ? "MAD" : event.getCurrency()) + ")";
        return switch (event.getEventType()) {
            case "TRANSFER_REJECTED_INSUFFICIENT_FUNDS" ->
                    "Client " + event.getClientId() + " : virement #" + event.getTransferId()
                            + amountInfo + " rejeté après 24 h pour fonds insuffisants.";
            case "TRANSFER_EXECUTED" ->
                    "Client " + event.getClientId() + " : virement #" + event.getTransferId()
                            + amountInfo + " exécuté avec succès.";
            case "TRANSFER_UPCOMING_REMINDER" ->
                    "Client " + event.getClientId() + " : rappel d'échéance pour le virement programmé #"
                            + event.getTransferId() + amountInfo + ".";
            case "LOW_BALANCE_ALERT" ->
                    "Client " + event.getClientId() + " : alerte solde bas sur le compte #"
                            + event.getSourceAccountId() + " — " + event.getMessage();
            case "CREDIT_DEBT_OVERRIDE_ALERT" ->
                    "Alerte Analyste Risque : dérogation directeur RM-02 sur le crédit #"
                            + event.getTransferId() + " (client #" + event.getClientId() + ")"
                            + amountInfo + " — " + event.getMessage();
            default ->
                    "Client " + event.getClientId() + " : événement " + event.getEventType()
                            + " sur virement #" + event.getTransferId() + amountInfo
                            + (event.getMessage() == null ? "" : " — " + event.getMessage());
        };
    }
}
