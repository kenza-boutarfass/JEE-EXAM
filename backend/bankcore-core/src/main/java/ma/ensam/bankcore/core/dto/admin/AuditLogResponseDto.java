package ma.ensam.bankcore.core.dto.admin;

import ma.ensam.bankcore.core.domain.entity.AuditLog;

import java.time.Instant;

public record AuditLogResponseDto(
        Long id,
        String actor,
        String actorRole,
        String action,
        String entityType,
        String entityId,
        String ipAddress,
        String details,
        Instant occurredAt
) {
    public static AuditLogResponseDto from(AuditLog log) {
        return new AuditLogResponseDto(
                log.getId(),
                log.getActor(),
                log.getActorRole(),
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getIpAddress(),
                log.getDetails(),
                log.getOccurredAt()
        );
    }
}
