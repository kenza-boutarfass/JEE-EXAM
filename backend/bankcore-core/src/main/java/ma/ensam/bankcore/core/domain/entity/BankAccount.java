package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.domain.exception.InsufficientFundsException;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(
        name = "bank_accounts",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_bank_accounts_number", columnNames = "account_number"),
                @UniqueConstraint(name = "uk_bank_accounts_rib", columnNames = "rib")
        }
)
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "account_type", discriminatorType = DiscriminatorType.STRING, length = 16)
@NamedQuery(
        name = "BankAccount.findByClientId",
        query = "SELECT a FROM BankAccount a WHERE a.owner.id = :clientId ORDER BY a.accountNumber"
)
public abstract class BankAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 34)
    @Column(name = "account_number", nullable = false, length = 34)
    private String accountNumber;

    @NotBlank
    @Size(max = 34)
    @Column(name = "rib", nullable = false, length = 34)
    private String rib;

    @Embedded
    @Valid
    @NotNull
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(
                    name = "balance_amount", nullable = false, precision = 19, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(
                    name = "balance_currency", nullable = false, length = 3))
    })
    private Money balance;

    @Embedded
    @Valid
    @NotNull
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(
                    name = "overdraft_amount", nullable = false, precision = 19, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(
                    name = "overdraft_currency", nullable = false, length = 3))
    })
    private Money overdraftLimit;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12)
    private AccountStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client owner;

    @OneToMany(mappedBy = "account", cascade = CascadeType.PERSIST)
    private List<AccountOperation> operations = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private long version;

    protected BankAccount() {
    }

    protected BankAccount(
            Client owner,
            String accountNumber,
            String rib,
            Money balance,
            Money overdraftLimit
    ) {
        this.owner = Objects.requireNonNull(owner, "owner is required");
        this.accountNumber = requiredText(accountNumber, "accountNumber");
        this.rib = requiredText(rib, "rib");
        this.balance = Objects.requireNonNull(balance, "balance is required");
        this.overdraftLimit = Objects.requireNonNull(overdraftLimit, "overdraftLimit is required");
        if (this.accountNumber.length() > 34 || this.rib.length() > 34) {
            throw new IllegalArgumentException("Account number and RIB must not exceed 34 characters");
        }
        if (balance.getCurrency() != overdraftLimit.getCurrency()) {
            throw new IllegalArgumentException("Balance and overdraft limit currencies must match");
        }
        if (overdraftLimit.isNegative()) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative");
        }
        this.status = AccountStatus.ACTIVE;
        owner.registerAccount(this);
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getRib() {
        return rib;
    }

    public Money getBalance() {
        return balance;
    }

    public Money getOverdraftLimit() {
        return overdraftLimit;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Client getOwner() {
        return owner;
    }

    public List<AccountOperation> getOperations() {
        return Collections.unmodifiableList(operations);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public long getVersion() {
        return version;
    }

    public Money getAvailableBalance() {
        return balance.add(overdraftLimit);
    }

    public AccountOperation debit(Money amount) {
        return debit(amount, null);
    }

    public AccountOperation debit(Money amount, String description) {
        requireActive();
        requirePositiveAmount(amount);
        Money updatedBalance = balance.subtract(amount);
        if (updatedBalance.compareTo(overdraftLimit.negate()) < 0) {
            throw new InsufficientFundsException();
        }
        balance = updatedBalance;
        return new AccountOperation(this, OperationDirection.DEBIT, amount, description);
    }

    public AccountOperation credit(Money amount) {
        return credit(amount, null);
    }

    public AccountOperation credit(Money amount, String description) {
        requireActive();
        requirePositiveAmount(amount);
        balance = balance.add(amount);
        return new AccountOperation(this, OperationDirection.CREDIT, amount, description);
    }

    public void block() {
        requireActive();
        status = AccountStatus.BLOCKED;
    }

    public void close() {
        if (status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Account is already closed");
        }
        status = AccountStatus.CLOSED;
    }

    void registerOperation(AccountOperation operation) {
        operations.add(operation);
    }

    @PrePersist
    private void beforeInsert() {
        createdAt = Instant.now();
    }

    private void requireActive() {
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
    }

    private void requirePositiveAmount(Money amount) {
        Objects.requireNonNull(amount, "amount is required");
        if (amount.getCurrency() != balance.getCurrency()) {
            throw new IllegalArgumentException("Amount currency must match account currency");
        }
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    private static String requiredText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " is required");
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return normalized;
    }
}
