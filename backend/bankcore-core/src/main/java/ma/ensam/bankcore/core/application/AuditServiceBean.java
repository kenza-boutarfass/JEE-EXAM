package ma.ensam.bankcore.core.application;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.application.exception.AuditImmutableException;
import ma.ensam.bankcore.core.domain.entity.AuditLog;
import ma.ensam.bankcore.core.dto.admin.AuditLogResponseDto;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Journal d'audit append-only (F-34, RM-08, S-17).
 * {@code REQUIRES_NEW} garantit que la trace d'audit (y compris un accès 403 refusé)
 * est persistée même si la transaction métier appelante est annulée.
 */
@Stateless
public class AuditServiceBean {
    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    private ClockProvider clock = new ClockProvider();

    public AuditServiceBean() {
    }

    AuditServiceBean(EntityManager entityManager, ClockProvider clock) {
        this.entityManager = Objects.requireNonNull(entityManager, "entityManager is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public AuditLogResponseDto record(
            String actor,
            String actorRole,
            String action,
            String entityType,
            String entityId,
            String ipAddress,
            String details
    ) {
        AuditLog entry = new AuditLog(
                actor,
                actorRole,
                action,
                entityType,
                entityId,
                ipAddress,
                details,
                clock.now()
        );
        entityManager.persist(entry);
        entityManager.flush();
        return AuditLogResponseDto.from(entry);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<AuditLogResponseDto> search(String actor, String entityType, Instant from, Instant to) {
        StringBuilder jpql = new StringBuilder("SELECT a FROM AuditLog a WHERE 1=1");
        if (actor != null && !actor.isBlank()) {
            jpql.append(" AND a.actor = :actor");
        }
        if (entityType != null && !entityType.isBlank()) {
            jpql.append(" AND a.entityType = :entityType");
        }
        if (from != null) {
            jpql.append(" AND a.occurredAt >= :from");
        }
        if (to != null) {
            jpql.append(" AND a.occurredAt <= :to");
        }
        jpql.append(" ORDER BY a.occurredAt DESC, a.id DESC");

        var query = entityManager.createQuery(jpql.toString(), AuditLog.class);
        if (actor != null && !actor.isBlank()) {
            query.setParameter("actor", actor.trim());
        }
        if (entityType != null && !entityType.isBlank()) {
            query.setParameter("entityType", entityType.trim());
        }
        if (from != null) {
            query.setParameter("from", from);
        }
        if (to != null) {
            query.setParameter("to", to);
        }
        return query.getResultList().stream().map(AuditLogResponseDto::from).toList();
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public String exportCsv(String actor, String entityType, Instant from, Instant to) {
        List<AuditLogResponseDto> entries = search(actor, entityType, from, to);
        StringBuilder csv = new StringBuilder();
        csv.append("id,occurredAt,actor,actorRole,action,entityType,entityId,ipAddress,details\n");
        for (AuditLogResponseDto e : entries) {
            csv.append(e.id()).append(',')
                    .append(escapeCsv(String.valueOf(e.occurredAt()))).append(',')
                    .append(escapeCsv(e.actor())).append(',')
                    .append(escapeCsv(e.actorRole())).append(',')
                    .append(escapeCsv(e.action())).append(',')
                    .append(escapeCsv(e.entityType())).append(',')
                    .append(escapeCsv(e.entityId())).append(',')
                    .append(escapeCsv(e.ipAddress())).append(',')
                    .append(escapeCsv(e.details())).append('\n');
        }
        return csv.toString();
    }

    /**
     * RM-08 : toute tentative de modification d'une entrée d'audit est refusée,
     * quel que soit le rôle (ADMIN inclus), et la tentative elle-même est journalisée.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void attemptModify(long auditLogId, String actor, String actorRole, String ipAddress) {
        record(
                actor,
                actorRole,
                "AUDIT_TAMPER_UPDATE_BLOCKED",
                "AUDIT_LOG",
                String.valueOf(auditLogId),
                ipAddress,
                "Blocked illegal update attempt on append-only audit log"
        );
        throw new AuditImmutableException(
                "RM-08: Audit log #" + auditLogId + " is append-only and cannot be modified even by ADMIN"
        );
    }

    /**
     * RM-08 : toute tentative de suppression d'une entrée d'audit est refusée,
     * quel que soit le rôle (ADMIN inclus), et la tentative elle-même est journalisée.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void attemptDelete(long auditLogId, String actor, String actorRole, String ipAddress) {
        record(
                actor,
                actorRole,
                "AUDIT_TAMPER_DELETE_BLOCKED",
                "AUDIT_LOG",
                String.valueOf(auditLogId),
                ipAddress,
                "Blocked illegal delete attempt on append-only audit log"
        );
        throw new AuditImmutableException(
                "RM-08: Audit log #" + auditLogId + " is append-only and cannot be deleted even by ADMIN"
        );
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
