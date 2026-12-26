package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(
        name = "beneficiaries",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_beneficiary_client_account",
                columnNames = {"client_id", "account_number"}
        )
)
public class Beneficiary {
    private static final Duration ACTIVATION_DELAY = Duration.ofHours(24);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @NotBlank
    @Size(max = 100)
    @Column(name = "beneficiary_name", nullable = false, length = 100)
    private String name;

    @NotBlank
    @Size(max = 100)
    @Column(name = "bank_name", nullable = false, length = 100)
    private String bankName;

    @NotBlank
    @Size(max = 34)
    @Column(name = "account_number", nullable = false, length = 34)
    private String accountNumber;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @NotNull
    @Column(name = "active_at", nullable = false, updatable = false)
    private Instant activeAt;

    protected Beneficiary() {
    }

    public Beneficiary(Client client, String name, String bankName, String accountNumber) {
        this.client = Objects.requireNonNull(client, "client is required");
        this.name = requiredText(name, "name");
        this.bankName = requiredText(bankName, "bankName");
        this.accountNumber = requiredText(accountNumber, "accountNumber").toUpperCase(Locale.ROOT);
        if (this.name.length() > 100 || this.bankName.length() > 100
                || this.accountNumber.length() > 34) {
            throw new IllegalArgumentException("Beneficiary field exceeds its maximum length");
        }
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public String getName() {
        return name;
    }

    public String getBankName() {
        return bankName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getActiveAt() {
        return activeAt;
    }

    public boolean isActiveAt(Instant instant) {
        Objects.requireNonNull(instant, "instant is required");
        if (activeAt == null) {
            throw new IllegalStateException("Beneficiary must be persisted before its activation state is checked");
        }
        return !instant.isBefore(activeAt);
    }

    @PrePersist
    private void beforeInsert() {
        createdAt = Instant.now();
        activeAt = createdAt.plus(ACTIVATION_DELAY);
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
