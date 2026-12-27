package ma.ensam.bankcore.core.application;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import ma.ensam.bankcore.core.application.exception.ApprovalRequiredException;
import ma.ensam.bankcore.core.application.exception.BeneficiaryNotActiveException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferCodeException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferRequestException;
import ma.ensam.bankcore.core.application.exception.TransferBlockedException;
import ma.ensam.bankcore.core.application.exception.TransferLimitExceededException;
import ma.ensam.bankcore.core.domain.entity.Beneficiary;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.CurrentAccount;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;
import ma.ensam.bankcore.core.domain.entity.TransferDraft;
import ma.ensam.bankcore.core.domain.entity.TransferSecurityBlock;
import ma.ensam.bankcore.core.domain.entity.TransferStatus;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.dto.transfer.TransferAmountDto;
import ma.ensam.bankcore.core.dto.transfer.TransferDraftCreateDto;
import ma.ensam.bankcore.core.dto.transfer.TransferDraftResponseDto;
import ma.ensam.bankcore.core.support.MutableClock;
import ma.ensam.bankcore.core.support.TestMigrations;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RM06Test {
    private static final String JDBC_URL =
            "jdbc:h2:mem:rm06-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";
    private static final Instant START = Instant.parse("2026-05-10T10:00:00Z");

    private static EntityManagerFactory entityManagerFactory;
    private final MutableClock clock = new MutableClock(START, ZoneOffset.UTC);
    private EntityManager entityManager;
    private TransferWorkflowBean workflow;
    private TransferServiceBean service;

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
    void beginTransaction() {
        entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
        service = new TransferServiceBean(
                entityManager,
                new AccountDebitServiceBean(entityManager),
                new ClockProvider(clock)
        );
        workflow = new TransferWorkflowBean(service, new ClockProvider(clock));
    }

    @AfterEach
    void commitAndClose() {
        try {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().commit();
            }
        } finally {
            entityManager.close();
        }
    }

    @Test
    void dailyExternalLimitIsCumulativeAndResetsNextDay() {
        Client client = createClient("RM06-DAILY", "250000.00");
        CurrentAccount account = createAccount(client, "100000.00");
        Beneficiary beneficiary = createActiveBeneficiary(client);

        TransferDraftResponseDto first = runTransfer(client, account, beneficiary, "12000.00", "first");
        assertEquals(TransferStatus.EXECUTED, first.status());
        assertEquals(money("88000.00"), balanceOf(account));

        RuntimeException limitFailure = assertThrows(
                TransferLimitExceededException.class,
                () -> runTransfer(client, account, beneficiary, "9000.00", "above limit")
        );
        assertTrue(limitFailure.getMessage().contains("20 000.00 MAD"));
        assertEquals(money("88000.00"), balanceOf(account));
        assertEquals(1L, operationCount(account));
        assertEquals(TransferStatus.REJECTED, lastDraftStatus(client));

        TransferDraftResponseDto atLimit = runTransfer(client, account, beneficiary, "8000.00", "exact limit");
        assertEquals(TransferStatus.EXECUTED, atLimit.status());
        assertEquals(money("80000.00"), balanceOf(account));
        assertEquals(2L, operationCount(account));

        clock.advance(Duration.ofDays(1));
        TransferDraftResponseDto nextDay = runTransfer(client, account, beneficiary, "10000.00", "next day");
        assertEquals(TransferStatus.EXECUTED, nextDay.status());
        assertEquals(money("70000.00"), balanceOf(account));
    }

    @Test
    void transfersAboveFiftyThousandRequireTwoDistinctApprovalsOtherThanRequester() {
        Client client = createClient("RM06-HIGH", "300000.00");
        CurrentAccount account = createAccount(client, "200000.00");
        Beneficiary beneficiary = createActiveBeneficiary(client);

        TransferDraftResponseDto started = workflow.start(
                new TransferDraftCreateDto(client.getId(), account.getId(), "requester")
        );
        workflow.chooseBeneficiary(beneficiary.getId());
        TransferDraftResponseDto awaitingCode = workflow.defineAmount(
                new TransferAmountDto(new BigDecimal("60000.00"), MonetaryCurrency.MAD, "High value", true)
        );
        String code = awaitingCode.simulatedConfirmationCode();
        assertNotNull(code);

        TransferDraftResponseDto awaitingApprovals = workflow.confirm(code);
        assertEquals(TransferStatus.AWAITING_APPROVALS, awaitingApprovals.status());
        assertEquals(money("200000.00"), balanceOf(account));
        assertEquals(0L, operationCount(account));

        TransferDraftResponseDto firstApproval = workflow.approve("approver-one");
        assertEquals(TransferStatus.AWAITING_APPROVALS, firstApproval.status());
        assertEquals(1, firstApproval.approvalCount());
        assertThrows(
                InvalidTransferRequestException.class,
                () -> workflow.approve("approver-one")
        );
        assertThrows(
                InvalidTransferRequestException.class,
                () -> workflow.approve("REQUESTER")
        );

        TransferDraftResponseDto executed = workflow.approve("approver-two");
        assertEquals(TransferStatus.EXECUTED, executed.status());
        assertEquals(2, executed.approvalCount());
        assertEquals(money("140000.00"), balanceOf(account));
        assertEquals(1L, operationCount(account));
        assertEquals(2L, approvalCount(executed.id()));
        workflow.close();

        assertThrows(
                ma.ensam.bankcore.core.application.exception.InvalidTransferStateException.class,
                () -> service.addApproval(executed.id(), "late-approver")
        );
    }

    @Test
    void fourthWrongCodeBlocksOnlineTransfersForTwentyFourHours() {
        Client client = createClient("RM06-BLOCK", "8000.00");
        CurrentAccount account = createAccount(client, "5000.00");
        Beneficiary beneficiary = createActiveBeneficiary(client);

        TransferDraftResponseDto started = workflow.start(
                new TransferDraftCreateDto(client.getId(), account.getId(), "requester")
        );
        workflow.chooseBeneficiary(beneficiary.getId());
        TransferDraftResponseDto withCode = workflow.defineAmount(
                new TransferAmountDto(new BigDecimal("1000.00"), MonetaryCurrency.MAD, "Block test", true)
        );
        String code = withCode.simulatedConfirmationCode();
        String wrongCode = code.equals("000000") ? "111111" : "000000";

        for (int remaining : new int[]{2, 1, 0}) {
            InvalidTransferCodeException failure = assertThrows(
                    InvalidTransferCodeException.class,
                    () -> workflow.confirm(wrongCode)
            );
            assertEquals(remaining, failure.getRemainingAttempts());
        }
        entityManager.flush();

        TransferBlockedException blocked = assertThrows(
                TransferBlockedException.class,
                () -> workflow.confirm(wrongCode)
        );
        workflow.close();
        assertEquals(clock.instant().plus(Duration.ofHours(24)), blocked.getBlockedUntil());
        entityManager.flush();

        TransferSecurityBlock securityBlock = entityManager.find(
                TransferSecurityBlock.class,
                client.getId()
        );
        assertNotNull(securityBlock);
        assertTrue(securityBlock.isActiveAt(clock.instant()));
        assertEquals(TransferStatus.REJECTED, entityManager.find(TransferDraft.class, started.id()).getStatus());
        assertEquals(4, entityManager.find(TransferDraft.class, started.id()).getFailedCodeAttempts());
        workflow.close();

        TransferDraftResponseDto blockedDraft = workflow.start(
                new TransferDraftCreateDto(client.getId(), account.getId(), "requester")
        );
        workflow.chooseBeneficiary(beneficiary.getId());
        workflow.defineAmount(
                new TransferAmountDto(new BigDecimal("500.00"), MonetaryCurrency.MAD, "While blocked", true)
        );
        assertThrows(TransferBlockedException.class, () -> workflow.confirm("123456"));
        assertEquals(money("5000.00"), balanceOf(account));
        workflow.close();

        clock.advance(Duration.ofHours(24).plusSeconds(1));
        TransferDraftResponseDto afterExpiry = runTransfer(client, account, beneficiary, "500.00", "after 24h");
        assertEquals(TransferStatus.EXECUTED, afterExpiry.status());
        assertEquals(money("4500.00"), balanceOf(account));
    }

    @Test
    void inactiveBeneficiaryCannotBeCreditedBeforeItsActivationDelay() {
        Client client = createClient("RM06-INACTIVE", "10000.00");
        CurrentAccount account = createAccount(client, "5000.00");
        Beneficiary beneficiary = new Beneficiary(client, "Pending", "Bank", "EXT-INACTIVE-001");
        entityManager.persist(beneficiary);
        entityManager.flush();

        TransferDraftResponseDto draft = workflow.start(
                new TransferDraftCreateDto(client.getId(), account.getId(), "requester")
        );
        workflow.chooseBeneficiary(beneficiary.getId());
        TransferDraftResponseDto withCode = workflow.defineAmount(
                new TransferAmountDto(new BigDecimal("500.00"), MonetaryCurrency.MAD, "Too early", true)
        );
        assertInstanceOf(
                BeneficiaryNotActiveException.class,
                assertThrows(BeneficiaryNotActiveException.class, () -> workflow.confirm(withCode.simulatedConfirmationCode()))
        );
        assertEquals(TransferStatus.AWAITING_CODE, entityManager.find(TransferDraft.class, draft.id()).getStatus());
        assertEquals(money("5000.00"), balanceOf(account));
        workflow.close();
    }

    private TransferDraftResponseDto runTransfer(
            Client client,
            CurrentAccount account,
            Beneficiary beneficiary,
            String amount,
            String description
    ) {
        TransferDraftResponseDto created = workflow.start(
                new TransferDraftCreateDto(client.getId(), account.getId(), "requester")
        );
        workflow.chooseBeneficiary(beneficiary.getId());
        TransferDraftResponseDto withCode = workflow.defineAmount(
                new TransferAmountDto(new BigDecimal(amount), MonetaryCurrency.MAD, description, true)
        );
        try {
            return workflow.confirm(withCode.simulatedConfirmationCode());
        } finally {
            workflow.close();
        }
    }

    private Client createClient(String cin, String monthlyIncome) {
        Client client = new Client(
                "Amina",
                "Bennis",
                cin,
                money(monthlyIncome),
                FamilyStatus.OTHER,
                "STANDARD"
        );
        entityManager.persist(client);
        entityManager.flush();
        return client;
    }

    private CurrentAccount createAccount(Client client, String balance) {
        CurrentAccount account = new CurrentAccount(
                client,
                "RM06-" + client.getCin(),
                "RIB-" + client.getCin(),
                money(balance),
                money("0.00")
        );
        entityManager.persist(account);
        entityManager.flush();
        return account;
    }

    private Beneficiary createActiveBeneficiary(Client client) {
        Beneficiary beneficiary = new Beneficiary(
                client,
                "External Bank",
                "Bank",
                "EXT-" + client.getCin()
        );
        entityManager.persist(beneficiary);
        entityManager.flush();
        entityManager.createNativeQuery(
                        "UPDATE beneficiaries SET created_at = :created, active_at = :active WHERE id = :id"
                )
                .setParameter("created", Timestamp.from(clock.instant().minus(Duration.ofHours(25))))
                .setParameter("active", Timestamp.from(clock.instant().minus(Duration.ofHours(1))))
                .setParameter("id", beneficiary.getId())
                .executeUpdate();
        entityManager.refresh(beneficiary);
        return beneficiary;
    }

    private Money balanceOf(CurrentAccount account) {
        entityManager.refresh(account);
        return account.getBalance();
    }

    private long operationCount(CurrentAccount account) {
        return entityManager.createQuery(
                        "SELECT COUNT(o) FROM AccountOperation o WHERE o.account.id = :id",
                        Long.class
                )
                .setParameter("id", account.getId())
                .getSingleResult();
    }

    private TransferStatus lastDraftStatus(Client client) {
        TransferDraft draft = entityManager.createQuery(
                        "SELECT d FROM TransferDraft d WHERE d.client.id = :clientId ORDER BY d.id DESC",
                        TransferDraft.class
                )
                .setParameter("clientId", client.getId())
                .setMaxResults(1)
                .getSingleResult();
        return draft.getStatus();
    }

    private long approvalCount(long draftId) {
        return entityManager.createQuery(
                        "SELECT COUNT(a) FROM TransferApproval a WHERE a.transfer.id = :draftId",
                        Long.class
                )
                .setParameter("draftId", draftId)
                .getSingleResult();
    }

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount), MonetaryCurrency.MAD);
    }
}
