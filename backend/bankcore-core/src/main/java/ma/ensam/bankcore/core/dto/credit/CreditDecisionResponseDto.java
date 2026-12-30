package ma.ensam.bankcore.core.dto.credit;

import ma.ensam.bankcore.core.domain.entity.CreditDecision;
import ma.ensam.bankcore.core.domain.entity.CreditValidationStage;

import java.time.Instant;

public record CreditDecisionResponseDto(
        Long id,
        CreditValidationStage stage,
        String actor,
        boolean approved,
        boolean overrideUsed,
        String comment,
        Instant decidedAt
) {
    public static CreditDecisionResponseDto from(CreditDecision decision) {
        return new CreditDecisionResponseDto(
                decision.getId(),
                decision.getStage(),
                decision.getActor(),
                decision.isApproved(),
                decision.isOverrideUsed(),
                decision.getComment(),
                decision.getDecidedAt()
        );
    }
}
