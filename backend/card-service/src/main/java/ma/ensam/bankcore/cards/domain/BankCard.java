package ma.ensam.bankcore.cards.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Carte bancaire simulée (F-15, RM-04) stockée dans la base dédiée de card-service.
 */
@Entity
@Table(name = "bank_cards")
public class BankCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "masked_pan", nullable = false, unique = true, length = 24)
    private String maskedPan;

    @Column(name = "holder_name", nullable = false, length = 120)
    private String holderName;

    @Column(name = "weekly_limit", nullable = false, precision = 19, scale = 2)
    private BigDecimal weeklyLimit;

    @Column(name = "temporary_limit", precision = 19, scale = 2)
    private BigDecimal temporaryLimit;

    @Column(name = "temporary_limit_expires_at")
    private Instant temporaryLimitExpiresAt;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private CardStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private long version;

    protected BankCard() {
    }

    public BankCard(
            Long clientId,
            Long accountId,
            String maskedPan,
            String holderName,
            BigDecimal weeklyLimit,
            LocalDate expiryDate
    ) {
        this.clientId = Objects.requireNonNull(clientId, "clientId is required");
        this.accountId = Objects.requireNonNull(accountId, "accountId is required");
        this.maskedPan = Objects.requireNonNull(maskedPan, "maskedPan is required");
        this.holderName = Objects.requireNonNull(holderName, "holderName is required").trim();
        this.weeklyLimit = Objects.requireNonNull(weeklyLimit, "weeklyLimit is required");
        this.expiryDate = Objects.requireNonNull(expiryDate, "expiryDate is required");
        this.status = CardStatus.ACTIVE;
    }

    public Long getId() { return id; }
    public Long getClientId() { return clientId; }
    public Long getAccountId() { return accountId; }
    public String getMaskedPan() { return maskedPan; }
    public String getHolderName() { return holderName; }
    public BigDecimal getWeeklyLimit() { return weeklyLimit; }
    public BigDecimal getTemporaryLimit() { return temporaryLimit; }
    public Instant getTemporaryLimitExpiresAt() { return temporaryLimitExpiresAt; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public CardStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    public BigDecimal effectiveWeeklyLimit(Instant now) {
        if (temporaryLimit != null && temporaryLimitExpiresAt != null && now.isBefore(temporaryLimitExpiresAt)) {
            return temporaryLimit;
        }
        return weeklyLimit;
    }

    public boolean isExpiredAt(LocalDate date) {
        return expiryDate.isBefore(date);
    }

    public boolean isExpiringSoonAt(LocalDate date) {
        return !isExpiredAt(date) && !expiryDate.isAfter(date.plusDays(30));
    }

    public void updateStatus(CardStatus newStatus) {
        if (this.status == CardStatus.OPPOSITION && newStatus == CardStatus.ACTIVE) {
            throw new IllegalStateException("A card in OPPOSITION cannot be reactivated");
        }
        this.status = Objects.requireNonNull(newStatus, "newStatus is required");
    }

    public void updateWeeklyLimit(BigDecimal newLimit) {
        if (newLimit == null || newLimit.signum() <= 0) {
            throw new IllegalArgumentException("Weekly limit must be positive");
        }
        this.weeklyLimit = newLimit;
    }

    public void applyTemporaryLimit(BigDecimal newTempLimit, Instant expiresAt) {
        if (newTempLimit == null || newTempLimit.compareTo(weeklyLimit) <= 0) {
            throw new IllegalArgumentException("Temporary limit must exceed standard weekly limit");
        }
        this.temporaryLimit = newTempLimit;
        this.temporaryLimitExpiresAt = Objects.requireNonNull(expiresAt, "expiresAt is required");
    }

    @PrePersist
    private void beforeInsert() {
        this.createdAt = Instant.now();
    }
}
