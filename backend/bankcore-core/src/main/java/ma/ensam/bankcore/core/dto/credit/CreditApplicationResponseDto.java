package ma.ensam.bankcore.core.dto.credit;

import ma.ensam.bankcore.core.domain.entity.CreditApplication;
import ma.ensam.bankcore.core.domain.entity.CreditApplicationStatus;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CreditApplicationResponseDto(
        Long id,
        Long clientId,
        BigDecimal principalAmount,
        MonetaryCurrency currency,
        int durationMonths,
        BigDecimal annualRatePercent,
        BigDecimal monthlyInstallment,
        BigDecimal totalInterest,
        BigDecimal totalRepayment,
        BigDecimal existingMonthlyDebt,
        BigDecimal monthlyIncomeSnapshot,
        BigDecimal debtRatioPercent,
        CreditApplicationStatus status,
        String requester,
        String purpose,
        boolean overrideApplied,
        String overrideBy,
        String overrideJustification,
        boolean analystAlerted,
        String rejectionReason,
        Instant createdAt,
        List<CreditDecisionResponseDto> decisions
) {
    public static CreditApplicationResponseDto from(
            CreditApplication app,
            List<CreditDecisionResponseDto> decisions
    ) {
        return new CreditApplicationResponseDto(
                app.getId(),
                app.getClient().getId(),
                app.getPrincipalAmount(),
                app.getCurrency(),
                app.getDurationMonths(),
                app.getAnnualRatePercent(),
                app.getMonthlyInstallment(),
                app.getTotalInterest(),
                app.getTotalRepayment(),
                app.getExistingMonthlyDebt(),
                app.getMonthlyIncomeSnapshot(),
                app.getDebtRatioPercent(),
                app.getStatus(),
                app.getRequester(),
                app.getPurpose(),
                app.isOverrideApplied(),
                app.getOverrideBy(),
                app.getOverrideJustification(),
                app.isAnalystAlerted(),
                app.getRejectionReason(),
                app.getCreatedAt(),
                decisions
        );
    }
}
