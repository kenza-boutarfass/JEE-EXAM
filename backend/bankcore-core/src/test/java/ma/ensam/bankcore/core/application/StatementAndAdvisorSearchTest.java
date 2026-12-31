package ma.ensam.bankcore.core.application;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import ma.ensam.bankcore.core.domain.entity.AccountOperation;
import ma.ensam.bankcore.core.domain.entity.BankAccount;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.CurrentAccount;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;
import ma.ensam.bankcore.core.domain.entity.OperationDirection;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.dto.account.MonthlyStatementDto;
import ma.ensam.bankcore.core.dto.client.ClientSearchPageDto;
import ma.ensam.bankcore.core.support.MutableClock;
import ma.ensam.bankcore.core.support.TestMigrations;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatementAndAdvisorSearchTest {
    private static final String JDBC_URL =
            "jdbc:h2:mem:statement-advisor-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";
    private static final Instant NOW = Instant.parse("2026-06-15T10:00:00Z");

    private static EntityManagerFactory entityManagerFactory;
    private EntityManager entityManager;
    private AccountServiceBean accountService;
    private ClientServiceBean clientService;
    private AdminServiceBean adminService;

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

    @BeforeEach
    void setUp() {
        entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
        ClockProvider clock = new ClockProvider(new MutableClock(NOW, ZoneOffset.UTC));
        accountService = new AccountServiceBean(entityManager);
        clientService = new ClientServiceBean(entityManager);
        AuditServiceBean auditService = new AuditServiceBean(entityManager, clock);
        adminService = new AdminServiceBean(entityManager, auditService, clock);
    }

    @AfterEach
    void tearDown() {
        if (entityManager != null) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
    }

    @Test
    void monthlyStatementAggregatesDebitsCreditsAndFiltersByMonth() {
        Client client = persistClient("STMT-1", "Amine", "Fassi");
        BankAccount account = new CurrentAccount(
                client,
                "ACC-STMT-1",
                "MA007STMT00000000000001",
                new Money(new BigDecimal("3000.00"), MonetaryCurrency.MAD),
                new Money(BigDecimal.ZERO, MonetaryCurrency.MAD)
        );
        entityManager.persist(account);

        AccountOperation op1 = new AccountOperation(
                account, OperationDirection.CREDIT, new Money(new BigDecimal("1200.00"), MonetaryCurrency.MAD),
                "Salaire juin"
        );
        AccountOperation op2 = new AccountOperation(
                account, OperationDirection.DEBIT, new Money(new BigDecimal("450.00"), MonetaryCurrency.MAD),
                "Loyer juin"
        );
        AccountOperation op3 = new AccountOperation(
                account, OperationDirection.DEBIT, new Money(new BigDecimal("999.00"), MonetaryCurrency.MAD),
                "Autre mois (mai)"
        );
        entityManager.persist(op1);
        entityManager.persist(op2);
        entityManager.persist(op3);
        entityManager.flush();

        setOccurredAt(op1.getId(), Instant.parse("2026-06-05T09:00:00Z"));
        setOccurredAt(op2.getId(), Instant.parse("2026-06-10T12:00:00Z"));
        setOccurredAt(op3.getId(), Instant.parse("2026-05-28T12:00:00Z"));
        entityManager.clear();

        MonthlyStatementDto june = accountService.monthlyStatement(account.getId(), 2026, 6);
        assertEquals(2, june.operationCount());
        assertEquals(new BigDecimal("1200.00"), june.totalCredits());
        assertEquals(new BigDecimal("450.00"), june.totalDebits());
        assertEquals(new BigDecimal("750.00"), june.netChange());
    }

    @Test
    void clientSearchFiltersByAssignedAdvisor() {
        Client c1 = persistClient("ADV-1", "Hiba", "Berrada");
        Client c2 = persistClient("ADV-2", "Omar", "Chraibi");
        adminService.assignClientToAdvisor(c1.getId(), "conseiller-01", "admin", "127.0.0.1");
        adminService.assignClientToAdvisor(c2.getId(), "conseiller-02", "admin", "127.0.0.1");

        ClientSearchPageDto page = clientService.search(null, null, null, null, "conseiller-01", 0, 20);
        assertEquals(1, page.totalElements());
        assertEquals("ADV-1", page.items().get(0).cin());
    }

    private Client persistClient(String cin, String firstName, String lastName) {
        Client client = new Client(
                firstName,
                lastName,
                cin,
                new Money(new BigDecimal("10000.00"), MonetaryCurrency.MAD),
                FamilyStatus.SINGLE,
                "STANDARD"
        );
        entityManager.persist(client);
        entityManager.flush();
        return client;
    }

    private void setOccurredAt(Long opId, Instant occurredAt) {
        entityManager.createNativeQuery("UPDATE account_operations SET occurred_at = :ts WHERE id = :id")
                .setParameter("ts", Timestamp.from(occurredAt))
                .setParameter("id", opId)
                .executeUpdate();
    }
}
