package ma.ensam.bankcore.core.dto.credit;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;

public record CreditSimulationRequestDto(
        @NotNull @DecimalMin("100.00") BigDecimal principalAmount,
        @NotNull MonetaryCurrency currency,
        @Min(1) @Max(360) int durationMonths,
        @NotNull @DecimalMin("0.00") BigDecimal annualRatePercent
) {
}
