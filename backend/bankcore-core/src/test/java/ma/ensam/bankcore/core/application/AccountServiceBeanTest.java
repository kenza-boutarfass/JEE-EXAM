package ma.ensam.bankcore.core.application;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import ma.ensam.bankcore.core.application.exception.ClientNotActiveException;
import ma.ensam.bankcore.core.application.exception.InvalidClientSearchException;
import ma.ensam.bankcore.core.application.exception.InvalidAccountRequestException;
import ma.ensam.bankcore.core.application.exception.DuplicateBeneficiaryException;
import ma.ensam.bankcore.core.domain.entity.BankAccount;
import ma.ensam.bankcore.core.domain.entity.Beneficiary;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.CurrentAccount;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;
import ma.ensam.bankcore.core.domain.entity.OperationDirection;
import ma.ensam.bankcore.core.domain.exception.InsufficientFundsException;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.dto.account.AccountOpeningRequestDto;
import ma.ensam.bankcore.core.dto.account.AccountOperationsPageDto;
import ma.ensam.bankcore.core.dto.account.BankAccountResponseDto;
import ma.ensam.bankcore.core.dto.account.BankAccountType;
import ma.ensam.bankcore.core.dto.client.ClientSearchPageDto;
import ma.ensam.bankcore.core.dto.beneficiary.BeneficiaryRequestDto;
import ma.ensam.bankcore.core.dto.beneficiary.BeneficiaryResponseDto;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.Duration;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountServiceBeanTest {
    private static final String JDBC_URL =
            "jdbc:h2:mem:account-service-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";

    private static EntityManagerFactory entityManagerFactory;

    @BeforeAll
    static void createEntityManagerFactory() throws Exception {
        try (Connection connection = DriverManager.getConnection(JDBC_URL, "sa", "");
             InputStreamReader migration = new InputStreamReader(
                     Objects.requireNonNull(
                             AccountServiceBeanTest.class.getResourceAsStream(
                                     "/db/migration/V1__client_account_model.sql"
                             )
                     ),
                     StandardCharsets.UTF_8
             );
             InputStreamReader documentMigration = new InputStreamReader(
                     Objects.requireNonNull(
                             AccountServiceBeanTest.class.getResourceAsStream(
                                     "/db/migration/V2__client_documents.sql"
                             )
                     ),
                     StandardCharsets.UTF_8
             );
             InputStreamReader beneficiaryMigration = new InputStreamReader(
                     Objects.requireNonNull(
                             AccountServiceBeanTest.class.getResourceAsStream(
                                     "/db/migration/V3__beneficiaries.sql"
                             )
                     ),
                     StandardCharsets.UTF_8
             )) {
            RunScript.execute(connection, migration);
            RunScript.execute(connection, documentMigration);
            RunScript.execute(connection, beneficiaryMigration);
            try (InputStreamReader transferMigration = new InputStreamReader(
                    Objects.requireNonNull(
                            AccountServiceBeanTest.class.getResourceAsStream(
                                    "/db/migration/V4__transfers.sql"
                            )
                    ),
                    StandardCharsets.UTF_8
            );
                 InputStreamReader scheduledMigration = new InputStreamReader(
                    Objects.requireNonNull(
                            AccountServiceBeanTest.class.getResourceAsStream(
                                    "/db/migration/V5__scheduled_transfers_and_rm01.sql"
                            )
                    ),
                    StandardCharsets.UTF_8
            );
                 InputStreamReader creditMigration = new InputStreamReader(
                    Objects.requireNonNull(
                            AccountServiceBeanTest.class.getResourceAsStream(
                                    "/db/migration/V6__credits_and_rm02.sql"
                            )
                    ),
                    StandardCharsets.UTF_8
            );
                 InputStreamReader adminAuditMigration = new InputStreamReader(
                    Objects.requireNonNull(
                            AccountServiceBeanTest.class.getResourceAsStream(
                                    "/db/migration/V7__admin_delegations_and_audit_rm08.sql"
                            )
                    ),
                    StandardCharsets.UTF_8
            );
                 InputStreamReader agencyProductsMigration = new InputStreamReader(
                    Objects.requireNonNull(
                            AccountServiceBeanTest.class.getResourceAsStream(
                                    "/db/migration/V8__agency_products_many_to_many.sql"
                            )
                    ),
                    StandardCharsets.UTF_8
            )) {
                RunScript.execute(connection, transferMigration);
                RunScript.execute(connection, scheduledMigration);
                RunScript.execute(connection, creditMigration);
                RunScript.execute(connection, adminAuditMigration);
                RunScript.execute(connection, agencyProductsMigration);
            }
        }
        entityManagerFactory = Persistence.createEntityManagerFactory(
                "bankcore-test",
                Map.of("jakarta.persistence.jdbc.url", JDBC_URL)
        );
    }

    @AfterAll
    static void closeEntityManagerFactory() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }

    @Test
    void opensCurrentAccountAndListsItsOperationsInPages() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Client client = new Client(
                    "Grace",
                    "Hopper",
                    "GH765432",
                    money("18000.00", MonetaryCurrency.MAD),
                    FamilyStatus.OTHER,
                    "STANDARD"
            );
            entityManager.persist(client);
            entityManager.flush();

            AccountServiceBean service = new AccountServiceBean(entityManager);
            BankAccountResponseDto account = service.openAccount(
                    client.getId(),
                    new AccountOpeningRequestDto(
                            BankAccountType.CURRENT,
                            MonetaryCurrency.MAD,
                            new BigDecimal("500.00"),
                            new BigDecimal("200.00")
                    )
            );

            assertEquals(34, account.accountNumber().length());
            assertEquals(34, account.rib().length());
            assertEquals(money("500.00", MonetaryCurrency.MAD), account.balance().toMoney());
            assertEquals(money("200.00", MonetaryCurrency.MAD), account.overdraftLimit().toMoney());
            assertEquals(1, service.findByClientId(client.getId()).size());
            assertEquals(
                    account.id(),
                    service.findByClientIdAndAccountId(client.getId(), account.id()).id()
            );

            service.openAccount(
                    client.getId(),
                    new AccountOpeningRequestDto(
                            BankAccountType.SAVINGS,
                            MonetaryCurrency.MAD,
                            new BigDecimal("300.00"),
                            null
                    )
            );
            ClientServiceBean clientService = new ClientServiceBean(entityManager);
            ClientSearchPageDto searchResult = clientService.search(
                    "grace hopper",
                    "gh765432",
                    "BC",
                    "standard",
                    0,
                    10
            );
            assertEquals(1, searchResult.totalElements());
            assertEquals(1, searchResult.items().size());
            assertEquals(client.getId(), searchResult.items().get(0).id());
            assertEquals(
                    0,
                    clientService.search(null, null, "%", null, 0, 10).totalElements()
            );
            assertThrows(
                    InvalidClientSearchException.class,
                    () -> clientService.search(null, null, null, null, 0, 101)
            );

            BankAccount persistedAccount = entityManager.find(BankAccount.class, account.id());
            persistedAccount.credit(money("10.00", MonetaryCurrency.MAD), "Deposit one");
            persistedAccount.debit(money("5.00", MonetaryCurrency.MAD), "Withdrawal two");
            entityManager.flush();

            AccountOperationsPageDto firstPage = service.findOperations(account.id(), 0, 1);
            AccountOperationsPageDto secondPage = service.findOperations(account.id(), 1, 1);
            assertEquals(2, firstPage.totalElements());
            assertEquals(1, firstPage.items().size());
            assertEquals(OperationDirection.DEBIT, firstPage.items().get(0).direction());
            assertEquals(OperationDirection.CREDIT, secondPage.items().get(0).direction());

            entityManager.getTransaction().commit();
        } finally {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
    }

    @Test
    void savingsAccountRejectsAnOverdraftRequest() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Client client = new Client(
                    "Katherine",
                    "Johnson",
                    "KJ123456",
                    money("12000.00", MonetaryCurrency.EUR),
                    FamilyStatus.OTHER,
                    "STANDARD"
            );
            entityManager.persist(client);
            entityManager.flush();

            AccountServiceBean service = new AccountServiceBean(entityManager);
            assertThrows(
                    InvalidAccountRequestException.class,
                    () -> service.openAccount(
                            client.getId(),
                            new AccountOpeningRequestDto(
                                    BankAccountType.SAVINGS,
                                    MonetaryCurrency.EUR,
                                    new BigDecimal("250.00"),
                                    new BigDecimal("1.00")
                            )
                    )
            );
            assertEquals(0, service.findByClientId(client.getId()).size());

            entityManager.getTransaction().rollback();
        } finally {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
    }

    @Test
    void closedClientCannotOpenAnAccount() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Client client = new Client(
                    "Dorothy",
                    "Vaughan",
                    "DV123456",
                    money("9000.00", MonetaryCurrency.MAD),
                    FamilyStatus.OTHER,
                    "STANDARD"
            );
            client.close();
            entityManager.persist(client);
            entityManager.flush();

            AccountServiceBean service = new AccountServiceBean(entityManager);
            assertThrows(
                    ClientNotActiveException.class,
                    () -> service.openAccount(
                            client.getId(),
                            new AccountOpeningRequestDto(
                                    BankAccountType.CURRENT,
                                    MonetaryCurrency.MAD,
                                    new BigDecimal("250.00"),
                                    BigDecimal.ZERO
                            )
                    )
            );
            assertEquals(0, service.findByClientId(client.getId()).size());

            entityManager.getTransaction().rollback();
        } finally {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
    }

    @Test
    void beneficiaryCannotBeUsedBeforeTwentyFourHoursAndDuplicateAccountIsRejected() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Client client = new Client(
                    "Katherine",
                    "Johnson",
                    "KJ654321",
                    money("12000.00", MonetaryCurrency.MAD),
                    FamilyStatus.OTHER,
                    "STANDARD"
            );
            entityManager.persist(client);
            entityManager.flush();

            BeneficiaryServiceBean service = new BeneficiaryServiceBean(entityManager);
            BeneficiaryRequestDto request = new BeneficiaryRequestDto(
                    "External recipient",
                    "Demo Bank",
                    "ma00-demo-123"
            );
            BeneficiaryResponseDto created = service.create(client.getId(), request);
            Beneficiary beneficiary = entityManager.find(Beneficiary.class, created.id());

            assertEquals(
                    Duration.ofHours(24),
                    Duration.between(created.createdAt(), created.activeAt())
            );
            assertFalse(created.active());
            assertFalse(beneficiary.isActiveAt(created.activeAt().minusNanos(1)));
            assertTrue(beneficiary.isActiveAt(created.activeAt()));
            assertEquals(1, service.findByClientId(client.getId()).size());
            assertEquals(
                    created.id(),
                    service.findByClientIdAndId(client.getId(), created.id()).id()
            );
            assertThrows(
                    DuplicateBeneficiaryException.class,
                    () -> service.create(
                            client.getId(),
                            new BeneficiaryRequestDto(
                                    "Other display name",
                                    "Demo Bank",
                                    " MA00-DEMO-123 "
                            )
                    )
            );

            entityManager.getTransaction().rollback();
        } finally {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
    }

    @Test
    void concurrentDebitsCannotSpendTheSameBalanceTwice() throws Exception {
        EntityManager setupEntityManager = entityManagerFactory.createEntityManager();
        long accountId;
        try {
            setupEntityManager.getTransaction().begin();
            Client client = new Client(
                    "Dorothy",
                    "Vaughan",
                    "DV654321",
                    money("9000.00", MonetaryCurrency.MAD),
                    FamilyStatus.OTHER,
                    "STANDARD"
            );
            setupEntityManager.persist(client);
            CurrentAccount account = new CurrentAccount(
                    client,
                    "concurrent-account",
                    "concurrent-rib",
                    money("100.00", MonetaryCurrency.MAD),
                    money("0.00", MonetaryCurrency.MAD)
            );
            setupEntityManager.persist(account);
            setupEntityManager.getTransaction().commit();
            accountId = account.getId();
        } finally {
            if (setupEntityManager.getTransaction().isActive()) {
                setupEntityManager.getTransaction().rollback();
            }
            setupEntityManager.close();
        }

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> first = executor.submit(
                    () -> attemptConcurrentDebit(accountId, ready, start)
            );
            Future<Boolean> second = executor.submit(
                    () -> attemptConcurrentDebit(accountId, ready, start)
            );

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            int successfulDebits = (first.get(10, TimeUnit.SECONDS) ? 1 : 0)
                    + (second.get(10, TimeUnit.SECONDS) ? 1 : 0);
            assertEquals(1, successfulDebits);
        } finally {
            start.countDown();
            executor.shutdownNow();
        }

        EntityManager verificationEntityManager = entityManagerFactory.createEntityManager();
        try {
            BankAccount persistedAccount = verificationEntityManager.find(BankAccount.class, accountId);
            assertEquals(money("25.00", MonetaryCurrency.MAD), persistedAccount.getBalance());
            assertEquals(
                    1L,
                    verificationEntityManager.createQuery(
                                    "SELECT COUNT(o) FROM AccountOperation o WHERE o.account.id = :accountId",
                                    Long.class
                            )
                            .setParameter("accountId", accountId)
                            .getSingleResult()
            );
        } finally {
            verificationEntityManager.close();
        }
    }

    private boolean attemptConcurrentDebit(
            long accountId,
            CountDownLatch ready,
            CountDownLatch start
    ) throws Exception {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            ready.countDown();
            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Concurrent debit test did not start");
            }
            new AccountDebitServiceBean(entityManager).debit(
                    accountId,
                    money("75.00", MonetaryCurrency.MAD),
                    "Concurrent debit test"
            );
            entityManager.getTransaction().commit();
            return true;
        } catch (InsufficientFundsException exception) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            return false;
        } finally {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
    }

    private static Money money(String amount, MonetaryCurrency currency) {
        return new Money(new BigDecimal(amount), currency);
    }
}
