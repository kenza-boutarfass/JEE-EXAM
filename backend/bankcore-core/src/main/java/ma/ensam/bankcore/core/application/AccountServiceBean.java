package ma.ensam.bankcore.core.application;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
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
import ma.ensam.bankcore.core.domain.entity.OperationDirection;
import ma.ensam.bankcore.core.domain.entity.SavingsAccount;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.dto.account.AccountOpeningRequestDto;
import ma.ensam.bankcore.core.dto.account.AccountOperationResponseDto;
import ma.ensam.bankcore.core.dto.account.AccountOperationsPageDto;
import ma.ensam.bankcore.core.dto.account.BankAccountResponseDto;
import ma.ensam.bankcore.core.dto.account.BankAccountType;
import ma.ensam.bankcore.core.dto.account.MonthlyStatementDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Stateless
public class AccountServiceBean {
    private static final int MAX_PAGE_SIZE = 100;

    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    @EJB
    private AccountDebitServiceBean debitService;

    public AccountServiceBean() {
    }

    AccountServiceBean(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.debitService = new AccountDebitServiceBean(entityManager);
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

    @Audited(action = "MONTHLY_STATEMENT_READ", entityType = "ACCOUNT_OPERATION")
    public MonthlyStatementDto monthlyStatement(long accountId, int year, int month) {
        if (year < 2000 || year > 2100 || month < 1 || month > 12) {
            throw new InvalidAccountRequestException("Year must be between 2000 and 2100 and month between 1 and 12");
        }
        BankAccount account = entityManager.find(BankAccount.class, accountId);
        if (account == null) {
            throw new BankAccountNotFoundException(accountId);
        }

        YearMonth ym = YearMonth.of(year, month);
        Instant start = ym.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = ym.plusMonths(1).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<AccountOperation> ops = entityManager.createQuery(
                        "SELECT o FROM AccountOperation o "
                                + "WHERE o.account.id = :accountId "
                                + "AND o.occurredAt >= :start AND o.occurredAt < :end "
                                + "ORDER BY o.occurredAt ASC, o.id ASC",
                        AccountOperation.class
                )
                .setParameter("accountId", accountId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();

        BigDecimal totalDebits = BigDecimal.ZERO.setScale(2);
        BigDecimal totalCredits = BigDecimal.ZERO.setScale(2);
        for (AccountOperation op : ops) {
            if (op.getDirection() == OperationDirection.DEBIT) {
                totalDebits = totalDebits.add(op.getAmount().getAmount());
            } else {
                totalCredits = totalCredits.add(op.getAmount().getAmount());
            }
        }
        BigDecimal netChange = totalCredits.subtract(totalDebits);
        List<AccountOperationResponseDto> dtos = ops.stream().map(AccountOperationResponseDto::from).toList();

        return new MonthlyStatementDto(
                account.getId(),
                account.getAccountNumber(),
                account.getRib(),
                account.getBalance().getCurrency(),
                year,
                month,
                totalDebits,
                totalCredits,
                netChange,
                account.getBalance().getAmount(),
                dtos.size(),
                dtos
        );
    }

    @Audited(action = "CASH_DEPOSIT", entityType = "ACCOUNT_OPERATION")
    public BankAccountResponseDto deposit(long accountId, Money amount, String description) {
        if (amount == null || !amount.isPositive()) {
            throw new InvalidAccountRequestException("Deposit amount must be positive");
        }
        BankAccount account = entityManager.find(BankAccount.class, accountId, LockModeType.PESSIMISTIC_WRITE);
        if (account == null) {
            throw new BankAccountNotFoundException(accountId);
        }
        account.credit(amount);
        AccountOperation operation = new AccountOperation(
                account,
                OperationDirection.CREDIT,
                amount,
                description == null || description.isBlank() ? "Dépôt en agence" : description.trim()
        );
        entityManager.persist(operation);
        entityManager.flush();
        return BankAccountResponseDto.from(account);
    }

    @Audited(action = "CASH_WITHDRAWAL", entityType = "ACCOUNT_OPERATION")
    public BankAccountResponseDto withdraw(long accountId, Money amount, String description) {
        if (amount == null || !amount.isPositive()) {
            throw new InvalidAccountRequestException("Withdrawal amount must be positive");
        }
        AccountDebitServiceBean activeDebit = debitService != null
                ? debitService
                : new AccountDebitServiceBean(entityManager);
        activeDebit.debit(
                accountId,
                amount,
                description == null || description.isBlank() ? "Retrait en agence" : description.trim()
        );
        BankAccount updated = entityManager.find(BankAccount.class, accountId);
        return BankAccountResponseDto.from(updated);
    }
}
