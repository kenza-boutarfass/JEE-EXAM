package ma.ensam.bankcore.core.domain.entity;

import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientTest {
    @Test
    void normalizesCinAndCanBeClosed() {
        Client client = new Client(
                "Ada",
                "Lovelace",
                " ab123456 ",
                money("12000.00"),
                FamilyStatus.OTHER,
                "STANDARD"
        );

        assertEquals("AB123456", client.getCin());
        client.close();
        assertEquals(ClientStatus.CLOSED, client.getStatus());
    }

    @Test
    void rejectsNegativeIncomeAndBlankIdentity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(
                        "Ada",
                        "Lovelace",
                        "AB123456",
                        money("-1.00"),
                        FamilyStatus.OTHER,
                        "STANDARD"
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(
                        " ",
                        "Lovelace",
                        "AB123456",
                        money("12000.00"),
                        FamilyStatus.OTHER,
                        "STANDARD"
                )
        );
    }

    @Test
    void closedClientCannotOpenAnotherAccount() {
        Client client = new Client(
                "Ada",
                "Lovelace",
                "AB123456",
                money("12000.00"),
                FamilyStatus.OTHER,
                "STANDARD"
        );
        client.close();

        assertThrows(
                IllegalStateException.class,
                () -> new SavingsAccount(client, "account-1", "rib-1", money("100.00"))
        );
    }

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount), MonetaryCurrency.MAD);
    }
}
