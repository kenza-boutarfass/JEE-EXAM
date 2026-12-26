package ma.ensam.bankcore.core.dto.account;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;

public record AccountOpeningRequestDto(
        @NotNull BankAccountType type,
        @NotNull MonetaryCurrency currency,
        @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal initialBalance,
        @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal overdraftLimit
) {
}
