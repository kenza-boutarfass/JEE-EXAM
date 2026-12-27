package ma.ensam.bankcore.core.application;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import ma.ensam.bankcore.core.domain.entity.Beneficiary;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.CurrentAccount;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;
import ma.ensam.bankcore.core.domain.entity.TransferDraft;
import ma.ensam.bankcore.core.domain.entity.TransferStatus;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.support.TestMigrations;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RM07Test {
    private static final String JDBC_URL =
            "jdbc:h2:mem:rm07-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL;LOCK_TIMEOUT=5000";
    private static final Instant NOW = Instant.parse("2026-05-10T10:00:00Z");

    private static EntityManagerFactory entityManagerFactory;

    @BeforeAll
    static void createSchema() throws Exception {
        TestMigrations.apply(JDBC_URL);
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
    void twoConcurrentTransferDebitsCannotSpendTheSameBalanceTwice() throws Exception {
        long[] ids = prepareScenario("RM07-CONCURRENT", "100.00", "0.00", "75.00", 2);
        long accountId = ids[0];
        long firstDraftId = ids[1];
        long secondDraftId = ids[2];

        TransferCodeResult[] results = executeConcurrently(firstDraftId, secondDraftId);

        assertExactlyOneExecution(results, accountId, "25.00", firstDraftId, secondDraftId);
    }

    @Test
    void twoConcurrentDebitsNeverExceedTheAuthorizedOverdraft() throws Exception {
        long[] ids = prepareScenario("RM07-OVERDRAFT", "100.00", "50.00", "100.00", 2);
        long accountId = ids[0];
        long firstDraftId = ids[1];
        long secondDraftId = ids[2];

        TransferCodeResult[] results = executeConcurrently(firstDraftId, secondDraftId);

        assertExactlyOneExecution(results, accountId, "0.00", firstDraftId, secondDraftId);
    }

    private long[] prepareScenario(
            String cin,
            String balance,
            String overdraft,
            String transferAmount,
            int draftCount
    ) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Client client = new Client(
                    "Youssef",
                    "Alaoui",
                    cin,
                    money("12000.00"),
                    FamilyStatus.OTHER,
                    "STANDARD"
            );
            entityManager.persist(client);
            CurrentAccount account = new CurrentAccount(
                    client,
                    "ACC-" + cin,
                    "RIB-" + cin,
                    money(balance),
                    money(overdraft)
            );
            entityManager.persist(account);
            Beneficiary beneficiary = new Beneficiary(client, "External", "Bank", "EXT-" + cin);
            entityManager.persist(beneficiary);
            entityManager.flush();
            entityManager.createNativeQuery(
                            "UPDATE beneficiaries SET created_at = :created, active_at = :active WHERE id = :id"
                    )
                    .setParameter("created", Timestamp.from(NOW.minus(Duration.ofHours(25))))
                    .setParameter("active", Timestamp.from(NOW.minus(Duration.ofHours(1))))
                    .setParameter("id", beneficiary.getId())
                    .executeUpdate();
            entityManager.refresh(beneficiary);

            long[] ids = new long[2 + draftCount];
            ids[0] = account.getId();
            for (int i = 0; i < draftCount; i++) {
                // Les brouillons sont créés directement pour fixer un code identique
                // et soumettre deux confirmations réellement simultanées.
                long draftId = createReadyDraft(
                        entityManager,
                        client,
                        account,
                        beneficiary,
                        new BigDecimal(transferAmount)
                );
                ids[1 + i] = draftId;
            }
            entityManager.getTransaction().commit();
            return ids;
        } finally {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
    }

    private long createReadyDraft(
            EntityManager entityManager,
            Client client,
            CurrentAccount account,
            Beneficiary beneficiary,
            BigDecimal amount
    ) {
        TransferDraft draft = new TransferDraft(client, account, "requester");
        entityManager.persist(draft);
        entityManager.flush();
        TransferServiceBean service = serviceFor(entityManager);
        service.setBeneficiary(draft.getId(), beneficiary.getId());
        service.setAmount(draft.getId(), new Money(amount, MonetaryCurrency.MAD), "123456", "RM-07", null);
        return draft.getId();
    }

    private TransferCodeResult[] executeConcurrently(long firstDraftId, long secondDraftId) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<TransferCodeResult> first = executor.submit(
                    () -> attemptCode(firstDraftId, ready, start)
            );
            Future<TransferCodeResult> second = executor.submit(
                    () -> attemptCode(secondDraftId, ready, start)
            );
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            return new TransferCodeResult[]{
                    first.get(15, TimeUnit.SECONDS),
                    second.get(15, TimeUnit.SECONDS)
            };
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }

    private TransferCodeResult attemptCode(long draftId, CountDownLatch ready, CountDownLatch start) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            ready.countDown();
            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Concurrent transfer test did not start");
            }
            TransferCodeResult result = serviceFor(entityManager).attemptCode(draftId, "123456");
            entityManager.getTransaction().commit();
            return result;
        } catch (Exception failure) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            return null;
        } finally {
            entityManager.close();
        }
    }

    private void assertExactlyOneExecution(
            TransferCodeResult[] results,
            long accountId,
            String expectedBalance,
            long firstDraftId,
            long secondDraftId
    ) {
        int accepted = 0;
        for (TransferCodeResult result : results) {
            if (result == null) {
                continue;
            }
            if (result.accepted()) {
                accepted++;
                assertEquals(TransferStatus.EXECUTED, result.transfer().status());
                assertNotNull(result.transfer().debitOperationId());
            } else {
                assertEquals("INSUFFICIENT_FUNDS", result.errorCode());
                assertTrue(result.errorMessage().contains("overdraft"));
            }
        }
        assertEquals(1, accepted, "At most one concurrent debit must succeed");

        EntityManager verification = entityManagerFactory.createEntityManager();
        try {
            assertEquals(money(expectedBalance), verification.find(CurrentAccount.class, accountId).getBalance());
            assertEquals(
                    1L,
                    verification.createQuery(
                                    "SELECT COUNT(o) FROM AccountOperation o WHERE o.account.id = :id",
                                    Long.class
                            )
                            .setParameter("id", accountId)
                            .getSingleResult()
            );
            long executedDrafts = verification.createQuery(
                            "SELECT COUNT(d) FROM TransferDraft d "
                                    + "WHERE d.id IN :ids AND d.status = :status",
                            Long.class
                    )
                    .setParameter("ids", java.util.List.of(firstDraftId, secondDraftId))
                    .setParameter("status", TransferStatus.EXECUTED)
                    .getSingleResult();
            assertEquals(1L, executedDrafts);
        } finally {
            verification.close();
        }
    }

    private static TransferServiceBean serviceFor(EntityManager entityManager) {
        return new TransferServiceBean(
                entityManager,
                new AccountDebitServiceBean(entityManager),
                new ClockProvider(java.time.Clock.fixed(NOW, java.time.ZoneOffset.UTC))
        );
    }

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount), MonetaryCurrency.MAD);
    }
}
