package ma.ensam.bankcore.core.application;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.application.exception.BankAccountNotFoundException;
import ma.ensam.bankcore.core.domain.entity.AccountOperation;
import ma.ensam.bankcore.core.domain.entity.BankAccount;
import ma.ensam.bankcore.core.domain.value.Money;

@Stateless
public class AccountDebitServiceBean {
    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    public AccountDebitServiceBean() {
    }

    AccountDebitServiceBean(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public long debit(long accountId, Money amount, String description) {
        BankAccount account = entityManager.find(
                BankAccount.class,
                accountId,
                LockModeType.PESSIMISTIC_WRITE
        );
        if (account == null) {
            throw new BankAccountNotFoundException(accountId);
        }

        AccountOperation operation = account.debit(amount, description);
        entityManager.persist(operation);
        entityManager.flush();
        return operation.getId();
    }
}
