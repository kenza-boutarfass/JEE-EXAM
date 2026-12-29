package ma.ensam.bankcore.core.dto.messaging;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

/**
 * Contrat d'événement JMS versionné entre bankcore-core et notification-service.
 */
public class TransferEventDto implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String CURRENT_SCHEMA_VERSION = "1.0";

    private String schemaVersion = CURRENT_SCHEMA_VERSION;
    private String eventId;
    private String correlationId;
    private String eventType;
    private String transferId;
    private String clientId;
    private String sourceAccountId;
    private String beneficiaryAccountId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String message;
    private LocalDateTime eventTimestamp;

    public TransferEventDto() {
    }

    public TransferEventDto(
            String transferId,
            String sourceAccountId,
            String beneficiaryAccountId,
            BigDecimal amount,
            String status
    ) {
        this(
                "transfer-" + transferId + "-" + status,
                UUID.randomUUID().toString(),
                "TRANSFER_" + status,
                transferId,
                null,
                sourceAccountId,
                beneficiaryAccountId,
                amount,
                "MAD",
                status,
                null,
                Instant.now()
        );
    }

    public TransferEventDto(
            String eventId,
            String correlationId,
            String eventType,
            String transferId,
            String clientId,
            String sourceAccountId,
            String beneficiaryAccountId,
            BigDecimal amount,
            String currency,
            String status,
            String message,
            Instant occurredAt
    ) {
        this.schemaVersion = CURRENT_SCHEMA_VERSION;
        this.eventId = eventId;
        this.correlationId = correlationId;
        this.eventType = eventType;
        this.transferId = transferId;
        this.clientId = clientId;
        this.sourceAccountId = sourceAccountId;
        this.beneficiaryAccountId = beneficiaryAccountId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.message = message;
        this.eventTimestamp = LocalDateTime.ofInstant(
                occurredAt == null ? Instant.now() : occurredAt,
                ZoneOffset.UTC
        );
    }

    public String getSchemaVersion() {
        return schemaVersion;
    }

    public void setSchemaVersion(String schemaVersion) {
        this.schemaVersion = schemaVersion;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getTransferId() {
        return transferId;
    }

    public void setTransferId(String transferId) {
        this.transferId = transferId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getSourceAccountId() {
        return sourceAccountId;
    }

    public void setSourceAccountId(String sourceAccountId) {
        this.sourceAccountId = sourceAccountId;
    }

    public String getBeneficiaryAccountId() {
        return beneficiaryAccountId;
    }

    public void setBeneficiaryAccountId(String beneficiaryAccountId) {
        this.beneficiaryAccountId = beneficiaryAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getEventTimestamp() {
        return eventTimestamp;
    }

    public void setEventTimestamp(LocalDateTime eventTimestamp) {
        this.eventTimestamp = eventTimestamp;
    }
}
