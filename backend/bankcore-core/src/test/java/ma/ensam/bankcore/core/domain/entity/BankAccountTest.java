package ma.ensam.bankcore.core.domain.entity;

import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.domain.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankAccountTest {
    @Test
    void debitRecordsTheOperationAndCannotExceedTheAuthorizedOverdraft() {
        Client owner = client();
        CurrentAccount account = new CurrentAccount(
                owner,
                "account-1",
                "rib-1",
                money("100.00"),
                money("50.00")
        );

        AccountOperation debit = account.debit(money("150.00"), "Cash withdrawal");

        assertEquals(money("-50.00"), account.getBalance());
        assertEquals(OperationDirection.DEBIT, debit.getDirection());
        assertEquals(money("150.00"), debit.getAmount());
        assertEquals("Cash withdrawal", debit.getDescription());
        assertEquals(1, account.getOperations().size());

        InsufficientFundsException exception = assertThrows(
                InsufficientFundsException.class,
                () -> account.debit(money("0.01"))
        );
        assertEquals(
                "Debit refused: it would exceed the authorized overdraft",
                exception.getMessage()
        );
        assertEquals(money("-50.00"), account.getBalance());
        assertEquals(1, account.getOperations().size());
    }

    @Test
    void creditRecordsTheOperation() {
        CurrentAccount account = new CurrentAccount(
                client(),
                "account-credit",
                "rib-credit",
                money("100.00"),
                money("0.00")
        );

        AccountOperation credit = account.credit(money("25.00"), "Cash deposit");

        assertEquals(money("125.00"), account.getBalance());
        assertEquals(OperationDirection.CREDIT, credit.getDirection());
        assertEquals(1, account.getOperations().size());
    }

    @Test
    void savingsAccountDoesNotPermitAnOverdraft() {
        SavingsAccount account = new SavingsAccount(client(), "account-2", "rib-2", money("20.00"));

        assertThrows(IllegalStateException.class, () -> account.debit(money("20.01")));
    }

    @Test
    void accountCannotUseAnAmountInAnotherCurrency() {
        CurrentAccount account = new CurrentAccount(
                client(),
                "account-3",
                "rib-3",
                money("100.00"),
                money("0.00")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> account.credit(new Money(new BigDecimal("1.00"), MonetaryCurrency.EUR))
        );
    }

    private static Client client() {
        return new Client("Ada", "Lovelace", "AB123456", money("1000.00"), FamilyStatus.OTHER, "STANDARD");
    }

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount), MonetaryCurrency.MAD);
    }
}
