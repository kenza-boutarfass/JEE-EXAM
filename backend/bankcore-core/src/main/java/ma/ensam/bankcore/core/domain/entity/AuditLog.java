package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.application.exception.AuditImmutableException;

import java.time.Instant;
import java.util.Objects;

/**
 * Journal d'audit strictement append-only (RM-08 / F-34 / S-17).
 * Aucune modification ni suppression n'est autorisée, même pour le rôle ADMIN.
 */
@Entity
@Table(
        name = "audit_logs",
        indexes = {
                @Index(name = "idx_audit_logs_occurred_at", columnList = "occurred_at"),
                @Index(name = "idx_audit_logs_actor", columnList = "actor, occurred_at"),
                @Index(name = "idx_audit_logs_entity", columnList = "entity_type, entity_id")
        }
)
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 80)
    @Column(name = "actor", nullable = false, updatable = false, length = 80)
    private String actor;

    @NotBlank
    @Size(max = 32)
    @Column(name = "actor_role", nullable = false, updatable = false, length = 32)
    private String actorRole;

    @NotBlank
    @Size(max = 64)
    @Column(name = "action", nullable = false, updatable = false, length = 64)
    private String action;

    @NotBlank
    @Size(max = 48)
    @Column(name = "entity_type", nullable = false, updatable = false, length = 48)
    private String entityType;

    @NotBlank
    @Size(max = 64)
    @Column(name = "entity_id", nullable = false, updatable = false, length = 64)
    private String entityId;

    @NotBlank
    @Size(max = 64)
    @Column(name = "ip_address", nullable = false, updatable = false, length = 64)
    private String ipAddress;

    @Size(max = 400)
    @Column(name = "details", updatable = false, length = 400)
    private String details;

    @NotNull
    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    protected AuditLog() {
    }

    public AuditLog(
            String actor,
            String actorRole,
            String action,
            String entityType,
            String entityId,
            String ipAddress,
            String details,
            Instant occurredAt
    ) {
        this.actor = required(actor, "actor", 80);
        this.actorRole = required(actorRole, "actorRole", 32);
        this.action = required(action, "action", 64);
        this.entityType = required(entityType, "entityType", 48);
        this.entityId = required(entityId, "entityId", 64);
        this.ipAddress = required(ipAddress, "ipAddress", 64);
        this.details = details == null ? null : truncate(details, 400);
        this.occurredAt = Objects.requireNonNull(occurredAt, "occurredAt is required");
    }

    public Long getId() { return id; }
    public String getActor() { return actor; }
    public String getActorRole() { return actorRole; }
    public String getAction() { return action; }
    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
    public String getIpAddress() { return ipAddress; }
    public String getDetails() { return details; }
    public Instant getOccurredAt() { return occurredAt; }

    @PreUpdate
    private void preventUpdate() {
        throw new AuditImmutableException("RM-08: Audit log entries are append-only and cannot be modified");
    }

    @PreRemove
    private void preventRemove() {
        throw new AuditImmutableException("RM-08: Audit log entries are append-only and cannot be deleted");
    }

    private static String required(String value, String field, int max) {
        Objects.requireNonNull(value, field + " is required");
        String trimmed = value.trim();
        return trimmed.isEmpty() ? "UNKNOWN" : truncate(trimmed, max);
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }
}
