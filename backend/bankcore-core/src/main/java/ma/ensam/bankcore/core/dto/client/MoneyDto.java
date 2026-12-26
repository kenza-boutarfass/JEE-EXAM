package ma.ensam.bankcore.core.dto.client;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;

public record MoneyDto(
        @NotNull @Digits(integer = 17, fraction = 2) BigDecimal amount,
        @NotNull MonetaryCurrency currency
) {
    public static MoneyDto from(Money money) {
        return new MoneyDto(money.getAmount(), money.getCurrency());
    }

    public Money toMoney() {
        return new Money(amount, currency);
    }
}
