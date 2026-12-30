package ma.ensam.bankcore.core.dto.credit;

import java.math.BigDecimal;

public record AmortizationLineDto(
        int installmentNumber,
        BigDecimal openingBalance,
        BigDecimal interest,
        BigDecimal principal,
        BigDecimal installmentAmount,
        BigDecimal closingBalance
) {
}
