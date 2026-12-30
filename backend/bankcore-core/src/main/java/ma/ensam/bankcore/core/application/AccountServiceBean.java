package ma.ensam.bankcore.core.application;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.application.audit.Audited;
import ma.ensam.bankcore.core.application.exception.BankAccountNotFoundException;
import ma.ensam.bankcore.core.application.exception.ClientNotActiveException;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.InvalidAccountRequestException;
import ma.ensam.bankcore.core.domain.entity.AccountOperation;
import ma.ensam.bankcore.core.domain.entity.BankAccount;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.ClientStatus;
import ma.ensam.bankcore.core.domain.entity.CurrentAccount;
import ma.ensam.bankcore.core.domain.entity.SavingsAccount;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.dto.account.AccountOpeningRequestDto;
import ma.ensam.bankcore.core.dto.account.AccountOperationResponseDto;
import ma.ensam.bankcore.core.dto.account.AccountOperationsPageDto;
import ma.ensam.bankcore.core.dto.account.BankAccountResponseDto;
import ma.ensam.bankcore.core.dto.account.BankAccountType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Stateless
public class AccountServiceBean {
    private static final int MAX_PAGE_SIZE = 100;

    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    public AccountServiceBean() {
    }

    AccountServiceBean(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Audited(action = "ACCOUNT_OPEN", entityType = "BANK_ACCOUNT")
    public BankAccountResponseDto openAccount(long clientId, AccountOpeningRequestDto request) {
        if (request == null || request.type() == null || request.currency() == null
                || request.initialBalance() == null) {
            throw new InvalidAccountRequestException("Account type, currency and initial balance are required");
        }

        BigDecimal overdraftAmount = request.overdraftLimit() == null
                ? BigDecimal.ZERO
                : request.overdraftLimit();
        if (overdraftAmount.signum() < 0 || request.initialBalance().signum() < 0) {
            throw new InvalidAccountRequestException("Opening amounts cannot be negative");
        }
        if (request.type() == BankAccountType.SAVINGS && overdraftAmount.signum() != 0) {
            throw new InvalidAccountRequestException("Savings accounts cannot have an overdraft");
        }

        Client owner = entityManager.find(Client.class, clientId);
        if (owner == null) {
            throw new ClientNotFoundException(clientId);
        }
        if (owner.getStatus() != ClientStatus.ACTIVE) {
            throw new ClientNotActiveException(clientId);
        }

        Money balance = new Money(request.initialBalance(), request.currency());
        String suffix = UUID.randomUUID().toString().replace("-", "");
        String accountNumber = "BC" + suffix;
        String rib = "MA" + suffix;
        BankAccount account = request.type() == BankAccountType.CURRENT
                ? new CurrentAccount(
                        owner,
                        accountNumber,
                        rib,
                        balance,
                        new Money(overdraftAmount, request.currency())
                )
                : new SavingsAccount(owner, accountNumber, rib, balance);

        entityManager.persist(account);
        entityManager.flush();
        return BankAccountResponseDto.from(account);
    }

    @Audited(action = "ACCOUNT_LIST_READ", entityType = "BANK_ACCOUNT")
    public List<BankAccountResponseDto> findByClientId(long clientId) {
        if (entityManager.find(Client.class, clientId) == null) {
            throw new ClientNotFoundException(clientId);
        }
        return entityManager.createNamedQuery("BankAccount.findByClientId", BankAccount.class)
                .setParameter("clientId", clientId)
                .getResultList()
                .stream()
                .map(BankAccountResponseDto::from)
                .toList();
    }

    @Audited(action = "ACCOUNT_READ", entityType = "BANK_ACCOUNT")
    public BankAccountResponseDto findByClientIdAndAccountId(long clientId, long accountId) {
        if (entityManager.find(Client.class, clientId) == null) {
            throw new ClientNotFoundException(clientId);
        }
        List<BankAccount> matches = entityManager.createQuery(
                        "SELECT a FROM BankAccount a WHERE a.id = :accountId AND a.owner.id = :clientId",
                        BankAccount.class
                )
                .setParameter("accountId", accountId)
                .setParameter("clientId", clientId)
                .setMaxResults(1)
                .getResultList();
        if (matches.isEmpty()) {
            throw new BankAccountNotFoundException(accountId);
        }
        return BankAccountResponseDto.from(matches.get(0));
    }

    @Audited(action = "OPERATION_LIST_READ", entityType = "ACCOUNT_OPERATION")
    public AccountOperationsPageDto findOperations(long accountId, int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE
                || page > Integer.MAX_VALUE / size) {
            throw new InvalidAccountRequestException("Page must be non-negative and size must be between 1 and 100");
        }
        if (entityManager.find(BankAccount.class, accountId) == null) {
            throw new BankAccountNotFoundException(accountId);
        }

        long totalElements = entityManager.createQuery(
                        "SELECT COUNT(o) FROM AccountOperation o WHERE o.account.id = :accountId",
                        Long.class
                )
                .setParameter("accountId", accountId)
                .getSingleResult();
        List<AccountOperationResponseDto> items = entityManager.createNamedQuery(
                        "AccountOperation.findChronologicalByAccountId",
                        AccountOperation.class
                )
                .setParameter("accountId", accountId)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList()
                .stream()
                .map(AccountOperationResponseDto::from)
                .toList();
        return new AccountOperationsPageDto(items, page, size, totalElements);
    }
}
