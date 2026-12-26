package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.domain.value.Money;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(
        name = "bank_clients",
        uniqueConstraints = @UniqueConstraint(name = "uk_bank_clients_cin", columnNames = "cin")
)
@NamedQuery(
        name = "Client.findByCin",
        query = "SELECT c FROM Client c WHERE c.cin = :cin"
)
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 80)
    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;

    @NotBlank
    @Size(max = 80)
    @Column(name = "last_name", nullable = false, length = 80)
    private String lastName;

    @NotBlank
    @Size(max = 30)
    @Column(name = "cin", nullable = false, length = 30)
    private String cin;

    @Embedded
    @Valid
    @NotNull
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(
                    name = "monthly_net_income", nullable = false, precision = 19, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(
                    name = "income_currency", nullable = false, length = 3))
    })
    private Money monthlyNetIncome;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "family_status", nullable = false, length = 16)
    private FamilyStatus familyStatus;

    @NotBlank
    @Size(max = 40)
    @Column(name = "client_segment", nullable = false, length = 40)
    private String segment;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12)
    private ClientStatus status;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.PERSIST)
    private List<BankAccount> accounts = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected Client() {
    }

    public Client(
            String firstName,
            String lastName,
            String cin,
            Money monthlyNetIncome,
            FamilyStatus familyStatus,
            String segment
    ) {
        updateProfile(firstName, lastName, cin, monthlyNetIncome, familyStatus, segment);
        this.status = ClientStatus.ACTIVE;
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getCin() {
        return cin;
    }

    public Money getMonthlyNetIncome() {
        return monthlyNetIncome;
    }

    public FamilyStatus getFamilyStatus() {
        return familyStatus;
    }

    public String getSegment() {
        return segment;
    }

    public ClientStatus getStatus() {
        return status;
    }

    public List<BankAccount> getAccounts() {
        return Collections.unmodifiableList(accounts);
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

    public void updateProfile(
            String firstName,
            String lastName,
            String cin,
            Money monthlyNetIncome,
            FamilyStatus familyStatus,
            String segment
    ) {
        this.firstName = requiredText(firstName, "firstName");
        this.lastName = requiredText(lastName, "lastName");
        this.cin = requiredText(cin, "cin").toUpperCase(Locale.ROOT);
        this.monthlyNetIncome = Objects.requireNonNull(monthlyNetIncome, "monthlyNetIncome is required");
        if (monthlyNetIncome.isNegative()) {
            throw new IllegalArgumentException("Monthly net income cannot be negative");
        }
        this.familyStatus = Objects.requireNonNull(familyStatus, "familyStatus is required");
        this.segment = requiredText(segment, "segment");
        if (this.firstName.length() > 80 || this.lastName.length() > 80
                || this.cin.length() > 30 || this.segment.length() > 40) {
            throw new IllegalArgumentException("Client profile field exceeds its maximum length");
        }
    }

    public void close() {
        status = ClientStatus.CLOSED;
    }

    void registerAccount(BankAccount account) {
        if (status != ClientStatus.ACTIVE) {
            throw new IllegalStateException("A closed client cannot open an account");
        }
        accounts.add(account);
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

    private static String requiredText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " is required");
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return normalized;
    }
}
