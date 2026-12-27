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
import ma.ensam.bankcore.core.application.exception.InvalidTransferCodeException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferRequestException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferStateException;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "transfer_drafts",
        indexes = {
                @Index(name = "idx_transfer_drafts_client_created", columnList = "client_id, created_at"),
                @Index(name = "idx_transfer_drafts_account_status", columnList = "source_account_id, status")
        }
)
public class TransferDraft {
    public static final int MAX_WRONG_CODES = 3;
    public static final String HIGH_VALUE_THRESHOLD = "50000.00";
    public static final String DAILY_EXTERNAL_LIMIT = "20000.00";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_account_id", nullable = false)
    private BankAccount sourceAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "beneficiary_id")
    private Beneficiary beneficiary;

    @Column(name = "amount", precision = 19, scale = 2)
    private java.math.BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", length = 3)
    private MonetaryCurrency currency;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private TransferStatus status;

    @NotBlank
    @Size(max = 80)
    @Column(name = "requester", nullable = false, length = 80)
    private String requester;

    @Size(max = 6)
    @Column(name = "confirmation_code", length = 6)
    private String confirmationCode;

    @Column(name = "failed_code_attempts", nullable = false)
    private int failedCodeAttempts;

    @Size(max = 200)
    @Column(name = "rejection_reason", length = 200)
    private String rejectionReason;

    @Size(max = 140)
    @Column(name = "description", length = 140)
    private String description;

    @Column(name = "debit_operation_id")
    private Long debitOperationId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "executed_at")
    private Instant executedAt;

    @Version
    private long version;

    protected TransferDraft() {
    }

    public TransferDraft(Client client, BankAccount sourceAccount, String requester) {
        this.client = Objects.requireNonNull(client, "client is required");
        this.sourceAccount = Objects.requireNonNull(sourceAccount, "sourceAccount is required");
        this.requester = requiredText(requester, "requester", 80);
        this.status = TransferStatus.DRAFT;
        this.failedCodeAttempts = 0;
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
        return amount == null ? null : new Money(amount, currency);
    }

    public TransferStatus getStatus() {
        return status;
    }

    public String getRequester() {
        return requester;
    }

    public String getConfirmationCode() {
        return confirmationCode;
    }

    public int getFailedCodeAttempts() {
        return failedCodeAttempts;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public String getDescription() {
        return description;
    }

    public Long getDebitOperationId() {
        return debitOperationId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getExecutedAt() {
        return executedAt;
    }

    public long getVersion() {
        return version;
    }

    public void setBeneficiary(Beneficiary beneficiary) {
        requireStatus(TransferStatus.DRAFT);
        this.beneficiary = Objects.requireNonNull(beneficiary, "beneficiary is required");
    }

    public void setAmount(Money amount, String code, String description) {
        requireStatus(TransferStatus.DRAFT);
        if (amount == null || !amount.isPositive()) {
            throw new InvalidTransferRequestException("Transfer amount must be positive");
        }
        if (amount.getCurrency() != sourceAccount.getBalance().getCurrency()) {
            throw new InvalidTransferRequestException("Transfer currency must match the source account currency");
        }
        this.amount = amount.getAmount();
        this.currency = amount.getCurrency();
        this.confirmationCode = Objects.requireNonNull(code, "confirmation code is required");
        this.description = description == null ? null : requiredText(description, "description", 140);
        this.status = TransferStatus.AWAITING_CODE;
    }

    public void verifyCode(String code) {
        requireStatus(TransferStatus.AWAITING_CODE);
        if (code == null || !code.equals(confirmationCode)) {
            throw new InvalidTransferCodeException(MAX_WRONG_CODES - failedCodeAttempts);
        }
    }

    public void recordWrongCode() {
        failedCodeAttempts++;
        if (isCodeBlockThresholdReached()) {
            markRejected("More than three wrong confirmation codes: online transfers blocked for 24 hours");
        }
    }

    public boolean isCodeBlockThresholdReached() {
        return failedCodeAttempts > MAX_WRONG_CODES;
    }

    public boolean isHighValue() {
        return amount != null && amount.compareTo(new java.math.BigDecimal(HIGH_VALUE_THRESHOLD)) > 0;
    }

    public void markAwaitingApprovals() {
        requireStatus(TransferStatus.AWAITING_CODE);
        this.status = TransferStatus.AWAITING_APPROVALS;
    }

    public void markExecuted(long debitOperationId, Instant executedAt) {
        if (status != TransferStatus.AWAITING_CODE && status != TransferStatus.AWAITING_APPROVALS) {
            throw new InvalidTransferStateException("Transfer is not ready for execution");
        }
        this.status = TransferStatus.EXECUTED;
        this.debitOperationId = debitOperationId;
        this.executedAt = Objects.requireNonNull(executedAt, "executedAt is required");
        this.confirmationCode = null;
    }

    public void markRejected(String reason) {
        if (status == TransferStatus.EXECUTED || status == TransferStatus.REJECTED) {
            throw new InvalidTransferStateException("Transfer cannot be rejected from its current state");
        }
        this.status = TransferStatus.REJECTED;
        this.confirmationCode = null;
        this.rejectionReason = reason == null ? null : requiredText(reason, "reason", 200);
    }

    public void requireStatus(TransferStatus expected) {
        if (status != expected) {
            throw new InvalidTransferStateException(
                    "Expected transfer status " + expected + " but found " + status
            );
        }
    }

    @PrePersist
    private void beforeInsert() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    private void beforeUpdate() {
        updatedAt = Instant.now();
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
}
