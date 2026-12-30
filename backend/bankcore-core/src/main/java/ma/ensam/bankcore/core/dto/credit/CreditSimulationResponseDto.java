package ma.ensam.bankcore.core.dto.credit;

import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;
import java.util.List;

public record CreditSimulationResponseDto(
        BigDecimal principalAmount,
        MonetaryCurrency currency,
        int durationMonths,
        BigDecimal annualRatePercent,
        BigDecimal monthlyInstallment,
        BigDecimal totalInterest,
        BigDecimal totalRepayment,
        List<AmortizationLineDto> amortizationSchedule
) {
}
