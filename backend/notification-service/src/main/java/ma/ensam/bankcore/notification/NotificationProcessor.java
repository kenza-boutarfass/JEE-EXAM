package ma.ensam.bankcore.notification;

import jakarta.ejb.ConcurrencyManagement;
import jakarta.ejb.ConcurrencyManagementType;
import jakarta.ejb.Singleton;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;

import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Traitement idempotent des événements JMS dans notification-service.
 * Déduplique strictement sur {@code eventId}, persiste l'historique (lu/non lu)
 * dans MongoDB (F-27), envoie l'email vers MailHog, le SMS simulé et la notification
 * temps réel WebSocket (F-26).
 */
@Singleton
@ConcurrencyManagement(ConcurrencyManagementType.BEAN)
public class NotificationProcessor {
    private static final Logger LOGGER = Logger.getLogger(NotificationProcessor.class.getName());

    private final MongoNotificationStore store;
    private final MailHogEmailSender emailSender;
    private final Clock clock;

    public NotificationProcessor() {
        this(Clock.systemUTC(), new MongoNotificationStore(), new MailHogEmailSender());
    }

    NotificationProcessor(Clock clock) {
        this(clock, new MongoNotificationStore("", "bankcore_notifications"), new MailHogEmailSender("localhost", 1025, "noreply@bankcore.ensam.ma", false));
    }

    NotificationProcessor(Clock clock, MongoNotificationStore store, MailHogEmailSender emailSender) {
        this.clock = Objects.requireNonNull(clock, "clock is required");
        this.store = Objects.requireNonNull(store, "store is required");
        this.emailSender = Objects.requireNonNull(emailSender, "emailSender is required");
    }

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

        if (!store.saveIfAbsent(candidate)) {
            LOGGER.info("[corr=" + correlationId + "] Doublon JMS ignoré (idempotence) : eventId="
                    + event.getEventId());
            return false;
        }

        // F-26: Email (MailHog), SMS simulé, WebSocket temps réel
        String recipientEmail = "client-" + (event.getClientId() == null ? "0" : event.getClientId()) + "@bankcore.ensam.ma";
        emailSender.sendEmail(recipientEmail, "[BankCore] " + event.getEventType(), summary);
        LOGGER.info("[corr=" + correlationId + "] SMS simulé envoyé : " + summary);
        NotificationWebSocketEndpoint.pushToClient(event.getClientId(), candidate);
        return true;
    }

    public Optional<NotificationRecord> markAsRead(String eventId) {
        return store.markAsRead(eventId, Instant.now(clock));
    }

    public List<NotificationRecord> findByClient(String clientId, boolean unreadOnly) {
        return store.findByClientId(clientId, unreadOnly);
    }

    public Collection<NotificationRecord> processedNotifications() {
        return Collections.unmodifiableCollection(store.findAll());
    }

    public boolean hasProcessed(String eventId) {
        return store.exists(eventId);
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
