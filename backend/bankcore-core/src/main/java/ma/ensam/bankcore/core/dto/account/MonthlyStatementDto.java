package ma.ensam.bankcore.core.dto.account;

import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;
import java.util.List;

/**
 * Relevé mensuel d'un compte bancaire (F-03).
 */
public record MonthlyStatementDto(
        Long accountId,
        String accountNumber,
        String rib,
        MonetaryCurrency currency,
        int year,
        int month,
        BigDecimal totalDebits,
        BigDecimal totalCredits,
        BigDecimal netChange,
        BigDecimal currentBalance,
        int operationCount,
        List<AccountOperationResponseDto> operations
) {
}
