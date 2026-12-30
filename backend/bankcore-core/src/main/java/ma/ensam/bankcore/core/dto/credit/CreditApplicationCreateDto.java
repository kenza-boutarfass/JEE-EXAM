package ma.ensam.bankcore.core.dto.credit;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;

public record CreditApplicationCreateDto(
        @NotNull @Positive Long clientId,
        @NotNull @DecimalMin("100.00") BigDecimal principalAmount,
        @NotNull MonetaryCurrency currency,
        @Min(1) @Max(360) int durationMonths,
        @NotNull @DecimalMin("0.00") BigDecimal annualRatePercent,
        @DecimalMin("0.00") BigDecimal existingMonthlyDebt,
        @NotBlank @Size(max = 80) String requester,
        @Size(max = 160) String purpose
) {
}
