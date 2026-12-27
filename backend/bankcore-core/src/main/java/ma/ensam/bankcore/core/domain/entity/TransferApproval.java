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
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "transfer_approvals",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_transfer_approval",
                columnNames = {"transfer_id", "approver"}
        )
)
public class TransferApproval {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transfer_id", nullable = false)
    private TransferDraft transfer;

    @NotBlank
    @Size(max = 80)
    @Column(name = "approver", nullable = false, length = 80)
    private String approver;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected TransferApproval() {
    }

    public TransferApproval(TransferDraft transfer, String approver) {
        this.transfer = Objects.requireNonNull(transfer, "transfer is required");
        String normalized = Objects.requireNonNull(approver, "approver is required").trim();
        if (normalized.isEmpty() || normalized.length() > 80) {
            throw new IllegalArgumentException("Approver must be non-blank and at most 80 characters");
        }
        this.approver = normalized;
    }

    public Long getId() {
        return id;
    }

    public TransferDraft getTransfer() {
        return transfer;
    }

    public String getApprover() {
        return approver;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @PrePersist
    private void beforeInsert() {
        createdAt = Instant.now();
    }
}
