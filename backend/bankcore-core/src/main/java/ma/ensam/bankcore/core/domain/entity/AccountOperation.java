package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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
import jakarta.persistence.NamedQuery;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.domain.value.Money;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "account_operations",
        indexes = @Index(name = "idx_operations_account_time", columnList = "account_id, occurred_at")
)
@NamedQuery(
        name = "AccountOperation.findChronologicalByAccountId",
        query = "SELECT o FROM AccountOperation o WHERE o.account.id = :accountId "
                + "ORDER BY o.occurredAt DESC, o.id DESC"
)
public class AccountOperation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private BankAccount account;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "direction", nullable = false, length = 8)
    private OperationDirection direction;

    @Embedded
    @Valid
    @NotNull
    private Money amount;

    @Size(max = 140)
    @Column(name = "description", length = 140)
    private String description;

    @NotNull
    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    protected AccountOperation() {
    }

    public AccountOperation(
            BankAccount account,
            OperationDirection direction,
            Money amount,
            String description
    ) {
        this.account = Objects.requireNonNull(account, "account is required");
        this.direction = Objects.requireNonNull(direction, "direction is required");
        this.amount = Objects.requireNonNull(amount, "amount is required");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Operation amount must be positive");
        }
        if (amount.getCurrency() != account.getBalance().getCurrency()) {
            throw new IllegalArgumentException("Operation currency must match account currency");
        }
        if (description != null && description.length() > 140) {
            throw new IllegalArgumentException("Description must not exceed 140 characters");
        }
        this.description = description == null ? null : description.trim();
        account.registerOperation(this);
    }

    public Long getId() {
        return id;
    }

    public BankAccount getAccount() {
        return account;
    }

    public OperationDirection getDirection() {
        return direction;
    }

    public Money getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    @PrePersist
    private void beforeInsert() {
        occurredAt = Instant.now();
    }
}
