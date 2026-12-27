package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "transfer_security_blocks")
public class TransferSecurityBlock {
    @Id
    @Column(name = "client_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false, insertable = false, updatable = false)
    private Client client;

    @NotNull
    @Column(name = "blocked_until", nullable = false)
    private Instant blockedUntil;

    @NotBlank
    @Size(max = 140)
    @Column(name = "reason", nullable = false, length = 140)
    private String reason;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected TransferSecurityBlock() {
    }

    public TransferSecurityBlock(Client client, Instant blockedUntil, String reason, Instant updatedAt) {
        this.client = Objects.requireNonNull(client, "client is required");
        this.id = client.getId();
        this.blockedUntil = Objects.requireNonNull(blockedUntil, "blockedUntil is required");
        String normalized = Objects.requireNonNull(reason, "reason is required").trim();
        if (normalized.isEmpty() || normalized.length() > 140) {
            throw new IllegalArgumentException("Reason must be non-blank and at most 140 characters");
        }
        this.reason = normalized;
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt is required");
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public Instant getBlockedUntil() {
        return blockedUntil;
    }

    public String getReason() {
        return reason;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void renew(Instant blockedUntil, String reason, Instant updatedAt) {
        this.blockedUntil = Objects.requireNonNull(blockedUntil, "blockedUntil is required");
        this.reason = Objects.requireNonNull(reason, "reason is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt is required");
    }

    public boolean isActiveAt(Instant instant) {
        return blockedUntil.isAfter(instant);
    }

    @PreUpdate
    private void beforeUpdate() {
        updatedAt = Instant.now();
    }
}
