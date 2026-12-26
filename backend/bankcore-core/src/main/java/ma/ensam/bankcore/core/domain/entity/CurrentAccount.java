package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import ma.ensam.bankcore.core.domain.value.Money;

@Entity
@DiscriminatorValue("CURRENT")
public class CurrentAccount extends BankAccount {
    protected CurrentAccount() {
    }

    public CurrentAccount(
            Client owner,
            String accountNumber,
            String rib,
            Money balance,
            Money overdraftLimit
    ) {
        super(owner, accountNumber, rib, balance, overdraftLimit);
    }
}
