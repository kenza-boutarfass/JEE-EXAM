package ma.ensam.bankcore.core.application;

import jakarta.jms.DeliveryMode;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSProducer;
import jakarta.jms.Queue;
import jakarta.jms.Topic;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import ma.ensam.bankcore.core.application.messaging.JmsTransferEventPublisher;
import ma.ensam.bankcore.core.application.messaging.TransferEventPublisher;
import ma.ensam.bankcore.core.domain.entity.Beneficiary;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.CurrentAccount;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;
import ma.ensam.bankcore.core.domain.entity.ScheduledTransferStatus;
import ma.ensam.bankcore.core.domain.entity.TransferRecurrence;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;
import ma.ensam.bankcore.core.dto.transfer.ScheduledTransferCreateDto;
import ma.ensam.bankcore.core.dto.transfer.ScheduledTransferResponseDto;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests RM-01, F-09 et F-10 avec horloge contrôlable ({@link MutableClock}) :
 * reprise toutes les 2 h pendant 24 h, expiration -> rejet + notification + exécution du suivant,
 * idempotence, virements permanents, rappels d'échéance et alertes solde bas.
 */
class RM01Test {
    private static final String JDBC_URL =
            "jdbc:h2:mem:rm01-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";
    private static final Instant START = Instant.parse("2026-06-01T08:00:00Z");

    private static EntityManagerFactory entityManagerFactory;
    private MutableClock clock;
    private EntityManager entityManager;
    private List<TransferEventDto> publishedEvents;
    private ScheduledTransferServiceBean scheduledService;
    private TransferRetryScheduler scheduler;
    private int sequence;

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
        clock = new MutableClock(START, ZoneOffset.UTC);
        entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
        publishedEvents = new ArrayList<>();
        TransferEventPublisher capturingPublisher = publishedEvents::add;
        scheduledService = new ScheduledTransferServiceBean(
                entityManager,
                new AccountDebitServiceBean(entityManager),
                capturingPublisher,
                new ClockProvider(clock)
        );
        scheduler = new TransferRetryScheduler(scheduledService);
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
    void insufficientFundsRetriesEveryTwoHoursAndSucceedsWhenFundsArriveWithinWindow() {
        Fixture fixture = createFixture(new BigDecimal("100.00"), BigDecimal.ZERO);

        ScheduledTransferResponseDto created = scheduledService.schedule(new ScheduledTransferCreateDto(
                fixture.client.getId(),
                fixture.account.getId(),
                fixture.beneficiary.getId(),
                new BigDecimal("500.00"),
                MonetaryCurrency.MAD,
                TransferRecurrence.ONE_TIME,
                START,
                "client-rm01",
                "Loyer juin",
                new BigDecimal("500.00")
        ));

        // t = 0h : fonds insuffisants -> mise en attente PENDING_RETRY, prochain essai à +2h
        assertEquals(1, scheduledService.processDueTransfers());
        ScheduledTransferResponseDto afterFirst = scheduledService.get(created.id());
        assertEquals(ScheduledTransferStatus.PENDING_RETRY, afterFirst.status());
        assertEquals(1, afterFirst.retryCount());
        assertEquals(START.plus(Duration.ofHours(2)), afterFirst.nextRetryAt());
        assertEquals(1, publishedEvents.size());
        assertEquals("TRANSFER_RETRY_SCHEDULED", publishedEvents.get(0).getEventType());

        // t = +1h : avant les 2 h -> aucune nouvelle tentative (idempotence)
        clock.advance(Duration.ofHours(1));
        assertEquals(0, scheduledService.processDueTransfers());
        assertEquals(1, scheduledService.get(created.id()).retryCount());

        // t = +2h : 2e tentative, toujours sans fonds -> retryCount = 2, prochain essai à +4h
        clock.advance(Duration.ofHours(1));
        assertEquals(1, scheduledService.processDueTransfers());
        ScheduledTransferResponseDto afterSecond = scheduledService.get(created.id());
        assertEquals(ScheduledTransferStatus.PENDING_RETRY, afterSecond.status());
        assertEquals(2, afterSecond.retryCount());
        assertEquals(START.plus(Duration.ofHours(4)), afterSecond.nextRetryAt());

        // Approvisionnement du compte (+600 MAD -> solde 700 MAD)
        fixture.account.credit(new Money(new BigDecimal("600.00"), MonetaryCurrency.MAD));
        entityManager.flush();

        // t = +4h : succès du virement + alerte solde bas (reste 200 MAD < 500 MAD)
        clock.advance(Duration.ofHours(2));
        scheduler.processPendingTransfers();
        ScheduledTransferResponseDto executed = scheduledService.get(created.id());
        assertEquals(ScheduledTransferStatus.EXECUTED, executed.status());
        assertNotNull(executed.lastDebitOperationId());
        assertEquals(1, executed.executionCount());
        assertEquals(new BigDecimal("200.00"), fixture.account.getBalance().getAmount());

        assertTrue(publishedEvents.stream().anyMatch(e -> "TRANSFER_EXECUTED".equals(e.getEventType())));
        assertTrue(publishedEvents.stream().anyMatch(e -> "LOW_BALANCE_ALERT".equals(e.getEventType())));

        // Reprise après redémarrage : relancer le traitement est strictement idempotent
        int eventsBefore = publishedEvents.size();
        assertEquals(0, scheduledService.processDueTransfers());
        assertEquals(eventsBefore, publishedEvents.size());
        assertEquals(new BigDecimal("200.00"), fixture.account.getBalance().getAmount());
    }

    @Test
    void expiredAfterTwentyFourHoursRejectsNotifiesClientAndExecutesNextQueuedTransfer() {
        Fixture fixture = createFixture(new BigDecimal("300.00"), BigDecimal.ZERO);

        // Virement #1 : 500 MAD (fonds insuffisants)
        ScheduledTransferResponseDto first = scheduledService.schedule(new ScheduledTransferCreateDto(
                fixture.client.getId(),
                fixture.account.getId(),
                fixture.beneficiary.getId(),
                new BigDecimal("500.00"),
                MonetaryCurrency.MAD,
                TransferRecurrence.ONE_TIME,
                START,
                "client-rm01",
                "Facture 1",
                new BigDecimal("50.00")
        ));

        // Virement #2 : 200 MAD (fonds suffisants, mais bloqué derrière #1 dans la file du compte)
        ScheduledTransferResponseDto second = scheduledService.schedule(new ScheduledTransferCreateDto(
                fixture.client.getId(),
                fixture.account.getId(),
                fixture.beneficiary.getId(),
                new BigDecimal("200.00"),
                MonetaryCurrency.MAD,
                TransferRecurrence.ONE_TIME,
                START.plus(Duration.ofHours(1)),
                "client-rm01",
                "Facture 2",
                new BigDecimal("50.00")
        ));

        // t = 0h..22h : 12 tentatives espacées de 2 h, #1 reste PENDING_RETRY et #2 attend
        for (int hour = 0; hour <= 22; hour += 2) {
            if (hour > 0) {
                clock.advance(Duration.ofHours(2));
            }
            assertEquals(1, scheduledService.processDueTransfers(), "Unexpected count at hour " + hour);
            assertEquals(ScheduledTransferStatus.PENDING_RETRY, scheduledService.get(first.id()).status());
            assertEquals(ScheduledTransferStatus.SCHEDULED, scheduledService.get(second.id()).status());
            assertEquals(new BigDecimal("300.00"), fixture.account.getBalance().getAmount());
        }

        // t = 24h : expiration de #1 -> rejet, notification client ET exécution immédiate de #2
        clock.advance(Duration.ofHours(2));
        int processedAtExpiry = scheduledService.processDueTransfers();
        assertEquals(2, processedAtExpiry);

        ScheduledTransferResponseDto rejectedFirst = scheduledService.get(first.id());
        ScheduledTransferResponseDto executedSecond = scheduledService.get(second.id());
        assertEquals(ScheduledTransferStatus.REJECTED, rejectedFirst.status());
        assertNull(rejectedFirst.nextRetryAt());
        assertEquals(ScheduledTransferStatus.EXECUTED, executedSecond.status());
        assertEquals(new BigDecimal("100.00"), fixture.account.getBalance().getAmount());

        TransferEventDto rejectionEvent = publishedEvents.stream()
                .filter(e -> "TRANSFER_REJECTED_INSUFFICIENT_FUNDS".equals(e.getEventType()))
                .findFirst()
                .orElseThrow();
        assertEquals(String.valueOf(first.id()), rejectionEvent.getTransferId());
        assertEquals(String.valueOf(fixture.client.getId()), rejectionEvent.getClientId());

        TransferEventDto executionEvent = publishedEvents.stream()
                .filter(e -> "TRANSFER_EXECUTED".equals(e.getEventType()))
                .findFirst()
                .orElseThrow();
        assertEquals(String.valueOf(second.id()), executionEvent.getTransferId());
    }

    @Test
    void recurringTransferSendsSingleReminderAndAdvancesToNextMonth() {
        Fixture fixture = createFixture(new BigDecimal("2000.00"), BigDecimal.ZERO);
        Instant dueAt = START.plus(Duration.ofHours(12));

        ScheduledTransferResponseDto recurring = scheduledService.schedule(new ScheduledTransferCreateDto(
                fixture.client.getId(),
                fixture.account.getId(),
                fixture.beneficiary.getId(),
                new BigDecimal("300.00"),
                MonetaryCurrency.MAD,
                TransferRecurrence.MONTHLY,
                dueAt,
                "client-rm01",
                "Épargne mensuelle",
                new BigDecimal("500.00")
        ));

        // Rappel F-10 envoyé une seule fois dans les 24 h avant l'échéance
        assertEquals(1, scheduledService.sendUpcomingReminders());
        assertEquals(0, scheduledService.sendUpcomingReminders());
        assertEquals(1, publishedEvents.stream()
                .filter(e -> "TRANSFER_UPCOMING_REMINDER".equals(e.getEventType()))
                .count());

        // À l'échéance : débit effectué et prochaine échéance avancée d'un mois
        clock.advance(Duration.ofHours(12));
        scheduler.processPendingTransfers();

        ScheduledTransferResponseDto afterExecution = scheduledService.get(recurring.id());
        assertEquals(ScheduledTransferStatus.SCHEDULED, afterExecution.status());
        assertEquals(1, afterExecution.executionCount());
        assertEquals(TransferRecurrence.MONTHLY.nextOccurrence(dueAt), afterExecution.nextExecutionAt());
        assertEquals(new BigDecimal("1700.00"), fixture.account.getBalance().getAmount());
    }

    @Test
    void jmsPublisherUsesPersistentDeliveryAndCorrelationId() {
        JMSContext jmsContext = mock(JMSContext.class);
        JMSProducer producer = mock(JMSProducer.class);
        Queue queue = mock(Queue.class);
        Topic topic = mock(Topic.class);

        when(jmsContext.createProducer()).thenReturn(producer);
        when(producer.setDeliveryMode(anyInt())).thenReturn(producer);
        when(producer.setJMSCorrelationID(anyString())).thenReturn(producer);
        when(producer.setProperty(anyString(), anyString())).thenReturn(producer);

        JmsTransferEventPublisher publisher = new JmsTransferEventPublisher(jmsContext, queue, topic);
        TransferEventDto event = new TransferEventDto(
                "evt-1",
                "corr-1",
                "TRANSFER_REJECTED_INSUFFICIENT_FUNDS",
                "42",
                "7",
                "10",
                "20",
                new BigDecimal("500.00"),
                "MAD",
                "REJECTED",
                "Insufficient funds after 24h",
                START
        );

        publisher.publish(event);

        verify(producer).setDeliveryMode(DeliveryMode.PERSISTENT);
        verify(producer).setJMSCorrelationID("corr-1");
        verify(producer).setProperty("eventId", "evt-1");
        verify(producer).setProperty("eventType", "TRANSFER_REJECTED_INSUFFICIENT_FUNDS");
        verify(producer).setProperty("schemaVersion", TransferEventDto.CURRENT_SCHEMA_VERSION);
        verify(producer).send(queue, event);
        verify(producer).send(topic, event);
    }

    private Fixture createFixture(BigDecimal initialBalance, BigDecimal overdraftLimit) {
        sequence++;
        Client client = new Client(
                "Salma",
                "Idrissi",
                "RM01-" + sequence,
                new Money(new BigDecimal("15000.00"), MonetaryCurrency.MAD),
                FamilyStatus.SINGLE,
                "STANDARD"
        );
        entityManager.persist(client);

        CurrentAccount account = new CurrentAccount(
                client,
                "RM01-ACC-" + sequence,
                String.format("00700000000000000002%04d", sequence),
                new Money(initialBalance, MonetaryCurrency.MAD),
                new Money(overdraftLimit, MonetaryCurrency.MAD)
        );
        entityManager.persist(account);

        Beneficiary beneficiary = new Beneficiary(
                client,
                "Bailleur " + sequence,
                "Banque Externe",
                String.format("01100000000000000002%04d", sequence)
        );
        entityManager.persist(beneficiary);
        entityManager.flush();
        entityManager.createNativeQuery(
                        "UPDATE beneficiaries SET created_at = :created, active_at = :active WHERE id = :id"
                )
                .setParameter("created", Timestamp.from(START.minus(Duration.ofHours(48))))
                .setParameter("active", Timestamp.from(START.minus(Duration.ofHours(24))))
                .setParameter("id", beneficiary.getId())
                .executeUpdate();
        entityManager.refresh(beneficiary);
        return new Fixture(client, account, beneficiary);
    }

    private record Fixture(Client client, CurrentAccount account, Beneficiary beneficiary) {
    }
}
