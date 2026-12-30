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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "credit_decisions",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_credit_decision_stage",
                columnNames = {"credit_application_id", "stage"}
        ),
        indexes = @Index(name = "idx_credit_decisions_application", columnList = "credit_application_id, decided_at")
)
public class CreditDecision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "credit_application_id", nullable = false)
    private CreditApplication application;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "stage", nullable = false, length = 24)
    private CreditValidationStage stage;

    @NotBlank
    @Size(max = 80)
    @Column(name = "actor", nullable = false, length = 80)
    private String actor;

    @Column(name = "approved", nullable = false)
    private boolean approved;

    @Column(name = "override_used", nullable = false)
    private boolean overrideUsed;

    @Size(max = 300)
    @Column(name = "comment", length = 300)
    private String comment;

    @NotNull
    @Column(name = "decided_at", nullable = false, updatable = false)
    private Instant decidedAt;

    protected CreditDecision() {
    }

    public CreditDecision(
            CreditApplication application,
            CreditValidationStage stage,
            String actor,
            boolean approved,
            boolean overrideUsed,
            String comment,
            Instant decidedAt
    ) {
        this.application = Objects.requireNonNull(application, "application is required");
        this.stage = Objects.requireNonNull(stage, "stage is required");
        this.actor = Objects.requireNonNull(actor, "actor is required").trim();
        this.approved = approved;
        this.overrideUsed = overrideUsed;
        this.comment = comment == null || comment.isBlank() ? null : comment.trim();
        this.decidedAt = Objects.requireNonNull(decidedAt, "decidedAt is required");
    }

    public Long getId() {
        return id;
    }

    public CreditApplication getApplication() {
        return application;
    }

    public CreditValidationStage getStage() {
        return stage;
    }

    public String getActor() {
        return actor;
    }

    public boolean isApproved() {
        return approved;
    }

    public boolean isOverrideUsed() {
        return overrideUsed;
    }

    public String getComment() {
        return comment;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }
}
