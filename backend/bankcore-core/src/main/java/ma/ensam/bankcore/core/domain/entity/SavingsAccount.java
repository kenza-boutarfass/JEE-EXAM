package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import ma.ensam.bankcore.core.domain.value.Money;

import java.util.Objects;

@Entity
@DiscriminatorValue("SAVINGS")
public class SavingsAccount extends BankAccount {
    protected SavingsAccount() {
    }

    public SavingsAccount(Client owner, String accountNumber, String rib, Money balance) {
        super(owner, accountNumber, rib, balance, zeroOverdraft(balance));
    }

    private static Money zeroOverdraft(Money balance) {
        return Money.zero(Objects.requireNonNull(balance, "balance is required").getCurrency());
    }
}
