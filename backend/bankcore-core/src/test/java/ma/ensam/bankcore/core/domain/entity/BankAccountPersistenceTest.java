package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import java.util.Objects;

import org.h2.tools.RunScript;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankAccountPersistenceTest {
    private static EntityManagerFactory entityManagerFactory;

    @BeforeAll
    static void createEntityManagerFactory() throws Exception {
        String jdbcUrl = "jdbc:h2:mem:bankcore-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";
        try (Connection connection = DriverManager.getConnection(jdbcUrl, "sa", "");
             InputStreamReader migration = new InputStreamReader(
                     Objects.requireNonNull(
                             BankAccountPersistenceTest.class.getResourceAsStream(
                                     "/db/migration/V1__client_account_model.sql"
                             )
                     ),
                     StandardCharsets.UTF_8
             );
             InputStreamReader documentMigration = new InputStreamReader(
                     Objects.requireNonNull(
                             BankAccountPersistenceTest.class.getResourceAsStream(
                                     "/db/migration/V2__client_documents.sql"
                             )
                     ),
                     StandardCharsets.UTF_8
             );
             InputStreamReader beneficiaryMigration = new InputStreamReader(
                     Objects.requireNonNull(
                             BankAccountPersistenceTest.class.getResourceAsStream(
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
                            BankAccountPersistenceTest.class.getResourceAsStream(
                                    "/db/migration/V4__transfers.sql"
                            )
                    ),
                    StandardCharsets.UTF_8
            );
                 InputStreamReader scheduledMigration = new InputStreamReader(
                    Objects.requireNonNull(
                            BankAccountPersistenceTest.class.getResourceAsStream(
                                    "/db/migration/V5__scheduled_transfers_and_rm01.sql"
                            )
                    ),
                    StandardCharsets.UTF_8
            );
                 InputStreamReader creditMigration = new InputStreamReader(
                    Objects.requireNonNull(
                            BankAccountPersistenceTest.class.getResourceAsStream(
                                    "/db/migration/V6__credits_and_rm02.sql"
                            )
                    ),
                    StandardCharsets.UTF_8
            );
                 InputStreamReader adminAuditMigration = new InputStreamReader(
                    Objects.requireNonNull(
                            BankAccountPersistenceTest.class.getResourceAsStream(
                                    "/db/migration/V7__admin_delegations_and_audit_rm08.sql"
                            )
                    ),
                    StandardCharsets.UTF_8
            );
                 InputStreamReader agencyProductsMigration = new InputStreamReader(
                    Objects.requireNonNull(
                            BankAccountPersistenceTest.class.getResourceAsStream(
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
        entityManagerFactory = Persistence.createEntityManagerFactory("bankcore-test");
    }

    @AfterAll
    static void closeEntityManagerFactory() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }

    @Test
    void persistsClientAccountAndChronologicalOperations() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();

            Client client = new Client(
                    "Ada",
                    "Lovelace",
                    "AB123456",
                    money("12000.00"),
                    FamilyStatus.OTHER,
                    "STANDARD"
            );
            CurrentAccount account = new CurrentAccount(
                    client,
                    "account-100",
                    "rib-100",
                    money("100.00"),
                    money("50.00")
            );
            SavingsAccount savingsAccount = new SavingsAccount(
                    client,
                    "account-200",
                    "rib-200",
                    money("250.00")
            );
            account.credit(money("25.00"));
            account.debit(money("10.00"));

            entityManager.persist(client);
            entityManager.flush();
            long firstVersion = account.getVersion();
            account.credit(money("1.00"), "Interest adjustment");
            entityManager.flush();
            assertTrue(account.getVersion() > firstVersion);

            Long clientId = client.getId();
            Long accountId = account.getId();
            Long savingsAccountId = savingsAccount.getId();
            entityManager.getTransaction().commit();
            entityManager.clear();

            Client loadedClient = entityManager.createNamedQuery("Client.findByCin", Client.class)
                    .setParameter("cin", "AB123456")
                    .getSingleResult();
            List<BankAccount> loadedAccounts = entityManager.createNamedQuery("BankAccount.findByClientId", BankAccount.class)
                    .setParameter("clientId", clientId)
                    .getResultList();
            BankAccount loadedAccount = loadedAccounts.stream()
                    .filter(candidate -> candidate.getAccountNumber().equals("account-100"))
                    .findFirst()
                    .orElseThrow();
            SavingsAccount loadedSavingsAccount = entityManager.find(SavingsAccount.class, savingsAccountId);
            List<AccountOperation> operations = entityManager.createNamedQuery(
                            "AccountOperation.findChronologicalByAccountId",
                            AccountOperation.class
                    )
                    .setParameter("accountId", accountId)
                    .getResultList();

            assertEquals(clientId, loadedClient.getId());
            assertNotNull(loadedClient.getCreatedAt());
            assertEquals(2, loadedClient.getAccounts().size());
            assertEquals(2, loadedAccounts.size());
            assertEquals("account-200", loadedSavingsAccount.getAccountNumber());
            assertEquals(money("0.00"), loadedSavingsAccount.getOverdraftLimit());
            assertEquals("account-100", loadedAccount.getAccountNumber());
            assertEquals(money("116.00"), loadedAccount.getBalance());
            assertEquals(3, operations.size());
            assertEquals(OperationDirection.CREDIT, operations.get(0).getDirection());
            assertEquals("Interest adjustment", operations.get(0).getDescription());
            assertEquals(OperationDirection.DEBIT, operations.get(1).getDirection());
            assertEquals(OperationDirection.CREDIT, operations.get(2).getDirection());
        } finally {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
    }

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount), MonetaryCurrency.MAD);
    }
}
