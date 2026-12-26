package ma.ensam.bankcore.core.domain.value;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {
    @Test
    void addsAmountsWithoutLosingCurrencyOrPrecision() {
        Money result = new Money(new BigDecimal("125.40"), MonetaryCurrency.MAD)
                .add(new Money(new BigDecimal("0.60"), MonetaryCurrency.MAD));

        assertEquals(new BigDecimal("126.00"), result.getAmount());
        assertEquals(MonetaryCurrency.MAD, result.getCurrency());
    }

    @Test
    void rejectsAmountsWithMoreThanTwoNonZeroDecimalPlaces() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Money(new BigDecimal("1.001"), MonetaryCurrency.MAD)
        );
    }

    @Test
    void refusesArithmeticAcrossCurrencies() {
        Money mad = new Money(new BigDecimal("10.00"), MonetaryCurrency.MAD);
        Money euro = new Money(new BigDecimal("10.00"), MonetaryCurrency.EUR);

        assertThrows(IllegalArgumentException.class, () -> mad.add(euro));
    }
}
