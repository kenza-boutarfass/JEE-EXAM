package ma.ensam.bankcore.core.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.domain.entity.AdvisorDelegation;

import java.time.Instant;

public record DelegationCreateDto(
        @NotBlank @Size(max = 80) String fromAdvisor,
        @NotBlank @Size(max = 80) String toAdvisor,
        @NotNull Instant startsAt,
        @NotNull Instant endsAt,
        @NotBlank @Size(max = 200) String reason
) {
    public record Response(
            Long id,
            String fromAdvisor,
            String toAdvisor,
            Instant startsAt,
            Instant endsAt,
            String reason,
            boolean revoked,
            String createdBy,
            Instant createdAt
    ) {
        public static Response from(AdvisorDelegation d) {
            return new Response(
                    d.getId(),
                    d.getFromAdvisor(),
                    d.getToAdvisor(),
                    d.getStartsAt(),
                    d.getEndsAt(),
                    d.getReason(),
                    d.isRevoked(),
                    d.getCreatedBy(),
                    d.getCreatedAt()
            );
        }
    }
}
