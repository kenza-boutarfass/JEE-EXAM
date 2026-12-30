package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.application.exception.InvalidAdminRequestException;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Délégation temporaire de portefeuille entre conseillers (F-35),
 * strictement bornée entre 1 et 30 jours et auditée.
 */
@Entity
@Table(
        name = "advisor_delegations",
        indexes = @Index(
                name = "idx_advisor_delegations_lookup",
                columnList = "from_advisor, to_advisor, revoked, starts_at, ends_at"
        )
)
public class AdvisorDelegation {
    public static final Duration MIN_DURATION = Duration.ofDays(1);
    public static final Duration MAX_DURATION = Duration.ofDays(30);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 80)
    @Column(name = "from_advisor", nullable = false, length = 80)
    private String fromAdvisor;

    @NotBlank
    @Size(max = 80)
    @Column(name = "to_advisor", nullable = false, length = 80)
    private String toAdvisor;

    @NotNull
    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @NotNull
    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @NotBlank
    @Size(max = 200)
    @Column(name = "reason", nullable = false, length = 200)
    private String reason;

    @Column(name = "revoked", nullable = false)
    private boolean revoked;

    @NotBlank
    @Size(max = 80)
    @Column(name = "created_by", nullable = false, length = 80)
    private String createdBy;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AdvisorDelegation() {
    }

    public AdvisorDelegation(
            String fromAdvisor,
            String toAdvisor,
            Instant startsAt,
            Instant endsAt,
            String reason,
            String createdBy,
            Instant createdAt
    ) {
        this.fromAdvisor = requireNonBlank(fromAdvisor, "fromAdvisor");
        this.toAdvisor = requireNonBlank(toAdvisor, "toAdvisor");
        if (this.fromAdvisor.equalsIgnoreCase(this.toAdvisor)) {
            throw new InvalidAdminRequestException("An advisor cannot delegate to themselves");
        }
        this.startsAt = Objects.requireNonNull(startsAt, "startsAt is required");
        this.endsAt = Objects.requireNonNull(endsAt, "endsAt is required");
        Duration duration = Duration.between(this.startsAt, this.endsAt);
        if (duration.compareTo(MIN_DURATION) < 0 || duration.compareTo(MAX_DURATION) > 0) {
            throw new InvalidAdminRequestException(
                    "Delegation duration must be between 1 and 30 days (inclusive)"
            );
        }
        this.reason = requireNonBlank(reason, "reason");
        this.createdBy = requireNonBlank(createdBy, "createdBy");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt is required");
        this.revoked = false;
    }

    public Long getId() { return id; }
    public String getFromAdvisor() { return fromAdvisor; }
    public String getToAdvisor() { return toAdvisor; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return endsAt; }
    public String getReason() { return reason; }
    public boolean isRevoked() { return revoked; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }

    public boolean isActiveAt(Instant now) {
        return !revoked && !now.isBefore(startsAt) && now.isBefore(endsAt);
    }

    public void revoke() {
        this.revoked = true;
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidAdminRequestException(field + " is required");
        }
        return value.trim();
    }
}
