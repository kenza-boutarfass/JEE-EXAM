package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.application.exception.InvalidTransferRequestException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferStateException;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.domain.value.Money;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Virement programmé ou permanent (F-09) avec suivi des tentatives RM-01
 * (retry toutes les 2 h pendant 24 h) et rappels d'échéance / alertes solde bas (F-10).
 */
@Entity
@Table(
        name = "scheduled_transfers",
        indexes = {
                @Index(
                        name = "idx_scheduled_transfers_account_status_next",
                        columnList = "source_account_id, status, next_execution_at, id"
                ),
                @Index(
                        name = "idx_scheduled_transfers_status_retry",
                        columnList = "status, next_retry_at"
                ),
                @Index(
                        name = "idx_scheduled_transfers_client",
                        columnList = "client_id, created_at"
                )
        }
)
public class ScheduledTransfer {
    public static final Duration RETRY_INTERVAL = Duration.ofHours(2);
    public static final Duration MAX_RETRY_WINDOW = Duration.ofHours(24);
    public static final BigDecimal DEFAULT_LOW_BALANCE_THRESHOLD = new BigDecimal("500.00");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_account_id", nullable = false)
    private BankAccount sourceAccount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "beneficiary_id", nullable = false)
    private Beneficiary beneficiary;

    @NotNull
    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false, length = 3)
    private MonetaryCurrency currency;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence", nullable = false, length = 16)
    private TransferRecurrence recurrence;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private ScheduledTransferStatus status;

    @NotBlank
    @Size(max = 80)
    @Column(name = "requester", nullable = false, length = 80)
    private String requester;

    @Size(max = 140)
    @Column(name = "description", length = 140)
    private String description;

    @NotNull
    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    @NotNull
    @Column(name = "next_execution_at", nullable = false)
    private Instant nextExecutionAt;

    @Column(name = "first_attempt_at")
    private Instant firstAttemptAt;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    @Column(name = "retry_count", nullable = false)
    private int retryCount;

    @Size(max = 200)
    @Column(name = "last_failure_reason", length = 200)
    private String lastFailureReason;

    @Column(name = "last_debit_operation_id")
    private Long lastDebitOperationId;

    @Column(name = "last_executed_at")
    private Instant lastExecutedAt;

    @Column(name = "reminder_sent_at")
    private Instant reminderSentAt;

    @Column(name = "execution_count", nullable = false)
    private int executionCount;

    @NotNull
    @Column(name = "low_balance_threshold", nullable = false, precision = 19, scale = 2)
    private BigDecimal lowBalanceThreshold;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected ScheduledTransfer() {
    }

    public ScheduledTransfer(
            Client client,
            BankAccount sourceAccount,
            Beneficiary beneficiary,
            Money amount,
            TransferRecurrence recurrence,
            Instant scheduledAt,
            String requester,
            String description,
            BigDecimal lowBalanceThreshold
    ) {
        this.client = Objects.requireNonNull(client, "client is required");
        this.sourceAccount = Objects.requireNonNull(sourceAccount, "sourceAccount is required");
        this.beneficiary = Objects.requireNonNull(beneficiary, "beneficiary is required");
        if (amount == null || !amount.isPositive()) {
            throw new InvalidTransferRequestException("Transfer amount must be positive");
        }
        if (amount.getCurrency() != sourceAccount.getBalance().getCurrency()) {
            throw new InvalidTransferRequestException("Transfer currency must match the source account currency");
        }
        this.amount = amount.getAmount();
        this.currency = amount.getCurrency();
        this.recurrence = Objects.requireNonNull(recurrence, "recurrence is required");
        this.scheduledAt = Objects.requireNonNull(scheduledAt, "scheduledAt is required");
        this.nextExecutionAt = scheduledAt;
        this.requester = requiredText(requester, "requester", 80);
        this.description = description == null ? null : requiredText(description, "description", 140);
        BigDecimal threshold = lowBalanceThreshold == null ? DEFAULT_LOW_BALANCE_THRESHOLD : lowBalanceThreshold;
        if (threshold.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidTransferRequestException("lowBalanceThreshold must be non-negative");
        }
        this.lowBalanceThreshold = threshold;
        this.status = ScheduledTransferStatus.SCHEDULED;
        this.retryCount = 0;
        this.executionCount = 0;
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public BankAccount getSourceAccount() {
        return sourceAccount;
    }

    public Beneficiary getBeneficiary() {
        return beneficiary;
    }

    public Money getAmount() {
        return new Money(amount, currency);
    }

    public TransferRecurrence getRecurrence() {
        return recurrence;
    }

    public ScheduledTransferStatus getStatus() {
        return status;
    }

    public String getRequester() {
        return requester;
    }

    public String getDescription() {
        return description;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public Instant getNextExecutionAt() {
        return nextExecutionAt;
    }

    public Instant getFirstAttemptAt() {
        return firstAttemptAt;
    }

    public Instant getNextRetryAt() {
        return nextRetryAt;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public String getLastFailureReason() {
        return lastFailureReason;
    }

    public Long getLastDebitOperationId() {
        return lastDebitOperationId;
    }

    public Instant getLastExecutedAt() {
        return lastExecutedAt;
    }

    public Instant getReminderSentAt() {
        return reminderSentAt;
    }

    public int getExecutionCount() {
        return executionCount;
    }

    public BigDecimal getLowBalanceThreshold() {
        return lowBalanceThreshold;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }

    public boolean isDueAt(Instant now) {
        if (status == ScheduledTransferStatus.SCHEDULED) {
            return !nextExecutionAt.isAfter(now);
        }
        if (status == ScheduledTransferStatus.PENDING_RETRY) {
            return (nextRetryAt != null && !nextRetryAt.isAfter(now)) || isRetryWindowExpiredAt(now);
        }
        return false;
    }

    public boolean isRetryWindowExpiredAt(Instant now) {
        return firstAttemptAt != null && !now.isBefore(firstAttemptAt.plus(MAX_RETRY_WINDOW));
    }

    public void recordSuccess(long debitOperationId, Instant now) {
        if (status != ScheduledTransferStatus.SCHEDULED && status != ScheduledTransferStatus.PENDING_RETRY) {
            throw new InvalidTransferStateException("Scheduled transfer cannot execute from status " + status);
        }
        this.lastDebitOperationId = debitOperationId;
        this.lastExecutedAt = Objects.requireNonNull(now, "now is required");
        this.executionCount++;
        this.firstAttemptAt = null;
        this.nextRetryAt = null;
        this.retryCount = 0;
        this.lastFailureReason = null;
        this.reminderSentAt = null;
        if (recurrence == TransferRecurrence.ONE_TIME) {
            this.status = ScheduledTransferStatus.EXECUTED;
        } else {
            this.status = ScheduledTransferStatus.SCHEDULED;
            this.nextExecutionAt = recurrence.nextOccurrence(this.nextExecutionAt);
        }
    }

    /**
     * Applique RM-01 en cas de fonds insuffisants.
     *
     * @return {@code true} si la fenêtre de 24 h est expirée et le virement est définitivement rejeté,
     *         {@code false} si une nouvelle tentative est planifiée dans 2 h.
     */
    public boolean recordInsufficientFunds(Instant now, String reason) {
        if (status != ScheduledTransferStatus.SCHEDULED && status != ScheduledTransferStatus.PENDING_RETRY) {
            throw new InvalidTransferStateException("Cannot record insufficient funds from status " + status);
        }
        String sanitizedReason = truncate(reason == null ? "Insufficient funds" : reason, 200);
        if (firstAttemptAt == null) {
            this.firstAttemptAt = now;
            this.retryCount = 1;
            this.status = ScheduledTransferStatus.PENDING_RETRY;
            this.nextRetryAt = now.plus(RETRY_INTERVAL);
            this.lastFailureReason = sanitizedReason;
            return false;
        }
        if (isRetryWindowExpiredAt(now)) {
            this.status = ScheduledTransferStatus.REJECTED;
            this.nextRetryAt = null;
            this.lastFailureReason = "Insufficient funds after 24-hour retry window";
            return true;
        }
        this.retryCount++;
        Instant candidateNextRetry = now.plus(RETRY_INTERVAL);
        Instant deadline = firstAttemptAt.plus(MAX_RETRY_WINDOW);
        this.nextRetryAt = candidateNextRetry.isAfter(deadline) ? deadline : candidateNextRetry;
        this.lastFailureReason = sanitizedReason;
        return false;
    }

    public void markReminderSent(Instant now) {
        this.reminderSentAt = Objects.requireNonNull(now, "now is required");
    }

    public void cancel() {
        if (status == ScheduledTransferStatus.EXECUTED || status == ScheduledTransferStatus.REJECTED) {
            throw new InvalidTransferStateException("Terminal scheduled transfer cannot be cancelled");
        }
        this.status = ScheduledTransferStatus.CANCELLED;
        this.nextRetryAt = null;
    }

    @PrePersist
    private void beforeInsert() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void beforeUpdate() {
        this.updatedAt = Instant.now();
    }

    private static String requiredText(String value, String fieldName, int maxLength) {
        Objects.requireNonNull(value, fieldName + " is required");
        String normalized = value.trim();
        if (normalized.isEmpty() || normalized.length() > maxLength) {
            throw new InvalidTransferRequestException(
                    fieldName + " must be non-blank and at most " + maxLength + " characters"
            );
        }
        return normalized;
    }

    private static String truncate(String value, int maxLength) {
        String trimmed = value.trim();
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }
}
