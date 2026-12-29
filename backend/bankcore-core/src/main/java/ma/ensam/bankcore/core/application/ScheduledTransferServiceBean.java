package ma.ensam.bankcore.core.application;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.application.exception.BankAccountNotFoundException;
import ma.ensam.bankcore.core.application.exception.ClientNotActiveException;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferRequestException;
import ma.ensam.bankcore.core.application.exception.TransferNotFoundException;
import ma.ensam.bankcore.core.application.messaging.TransferEventPublisher;
import ma.ensam.bankcore.core.domain.entity.AccountStatus;
import ma.ensam.bankcore.core.domain.entity.BankAccount;
import ma.ensam.bankcore.core.domain.entity.Beneficiary;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.ClientStatus;
import ma.ensam.bankcore.core.domain.entity.ScheduledTransfer;
import ma.ensam.bankcore.core.domain.entity.ScheduledTransferStatus;
import ma.ensam.bankcore.core.domain.exception.InsufficientFundsException;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;
import ma.ensam.bankcore.core.dto.transfer.ScheduledTransferCreateDto;
import ma.ensam.bankcore.core.dto.transfer.ScheduledTransferResponseDto;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Gestion de la file différée des virements programmés/permanents (F-09),
 * des rappels d'échéance / alertes solde bas (F-10) et de la règle RM-01
 * (retry toutes les 2 h pendant 24 h, puis rejet, notification et exécution du suivant).
 */
@Stateless
public class ScheduledTransferServiceBean {
    private static final Duration REMINDER_LEAD_TIME = Duration.ofHours(24);

    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    @EJB
    private AccountDebitServiceBean debitService;

    @EJB
    private TransferEventPublisher eventPublisher;

    private ClockProvider clock = new ClockProvider();

    public ScheduledTransferServiceBean() {
    }

    ScheduledTransferServiceBean(
            EntityManager entityManager,
            AccountDebitServiceBean debitService,
            TransferEventPublisher eventPublisher,
            ClockProvider clock
    ) {
        this.entityManager = Objects.requireNonNull(entityManager, "entityManager is required");
        this.debitService = Objects.requireNonNull(debitService, "debitService is required");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public ScheduledTransferResponseDto schedule(ScheduledTransferCreateDto request) {
        Objects.requireNonNull(request, "request is required");
        Client client = entityManager.find(Client.class, request.clientId());
        if (client == null) {
            throw new ClientNotFoundException(request.clientId());
        }
        if (client.getStatus() != ClientStatus.ACTIVE) {
            throw new ClientNotActiveException(request.clientId());
        }
        BankAccount account = entityManager.find(BankAccount.class, request.sourceAccountId());
        if (account == null) {
            throw new BankAccountNotFoundException(request.sourceAccountId());
        }
        if (!account.getOwner().getId().equals(request.clientId())) {
            throw new InvalidTransferRequestException("Source account does not belong to the client");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidTransferRequestException("Source account is not active");
        }
        Beneficiary beneficiary = entityManager.find(Beneficiary.class, request.beneficiaryId());
        if (beneficiary == null || !beneficiary.getClient().getId().equals(request.clientId())) {
            throw new InvalidTransferRequestException("Beneficiary does not belong to the client");
        }
        if (request.currency() != MonetaryCurrency.MAD) {
            throw new InvalidTransferRequestException("Scheduled external transfers are only supported in MAD");
        }

        ScheduledTransfer transfer = new ScheduledTransfer(
                client,
                account,
                beneficiary,
                new Money(request.amount(), request.currency()),
                request.recurrence(),
                request.scheduledAt(),
                request.requester(),
                request.description(),
                request.lowBalanceThreshold()
        );
        entityManager.persist(transfer);
        entityManager.flush();
        return ScheduledTransferResponseDto.from(transfer);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public ScheduledTransferResponseDto get(long id) {
        return ScheduledTransferResponseDto.from(findTransfer(id));
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<ScheduledTransferResponseDto> listForClient(long clientId) {
        return entityManager.createQuery(
                        "SELECT s FROM ScheduledTransfer s "
                                + "JOIN FETCH s.client "
                                + "JOIN FETCH s.sourceAccount "
                                + "JOIN FETCH s.beneficiary "
                                + "WHERE s.client.id = :clientId "
                                + "ORDER BY s.nextExecutionAt ASC, s.id ASC",
                        ScheduledTransfer.class
                )
                .setParameter("clientId", clientId)
                .getResultList()
                .stream()
                .map(ScheduledTransferResponseDto::from)
                .toList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public ScheduledTransferResponseDto cancel(long id) {
        ScheduledTransfer transfer = findForUpdate(id);
        transfer.cancel();
        entityManager.flush();
        return ScheduledTransferResponseDto.from(transfer);
    }

    /**
     * Traite la file des virements arrivés à échéance et des reprises RM-01.
     * Par compte source, un virement en {@code PENDING_RETRY} bloque les virements
     * suivants jusqu'à son exécution ou son expiration au bout de 24 h (auquel cas
     * il est rejeté, le client est notifié et le suivant de la file est immédiatement traité).
     *
     * @return nombre de virements traités (exécutés, mis en retry ou rejetés)
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public int processDueTransfers() {
        Instant now = clock.now();
        List<Long> accountIds = entityManager.createQuery(
                        "SELECT DISTINCT s.sourceAccount.id FROM ScheduledTransfer s "
                                + "WHERE s.status = :pending "
                                + "OR (s.status = :scheduled AND s.nextExecutionAt <= :now) "
                                + "ORDER BY s.sourceAccount.id ASC",
                        Long.class
                )
                .setParameter("pending", ScheduledTransferStatus.PENDING_RETRY)
                .setParameter("scheduled", ScheduledTransferStatus.SCHEDULED)
                .setParameter("now", now)
                .getResultList();

        int processed = 0;
        for (Long accountId : accountIds) {
            processed += processAccountQueue(accountId, now);
        }
        return processed;
    }

    /**
     * Envoie les rappels d'échéance (F-10) pour les virements programmés dans les
     * prochaines 24 h n'ayant pas encore reçu de rappel.
     *
     * @return nombre de rappels publiés
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public int sendUpcomingReminders() {
        Instant now = clock.now();
        Instant horizon = now.plus(REMINDER_LEAD_TIME);
        List<ScheduledTransfer> upcoming = entityManager.createQuery(
                        "SELECT s FROM ScheduledTransfer s "
                                + "WHERE s.status = :scheduled "
                                + "AND s.reminderSentAt IS NULL "
                                + "AND s.nextExecutionAt > :now "
                                + "AND s.nextExecutionAt <= :horizon "
                                + "ORDER BY s.nextExecutionAt ASC, s.id ASC",
                        ScheduledTransfer.class
                )
                .setParameter("scheduled", ScheduledTransferStatus.SCHEDULED)
                .setParameter("now", now)
                .setParameter("horizon", horizon)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();

        int sent = 0;
        for (ScheduledTransfer transfer : upcoming) {
            transfer.markReminderSent(now);
            entityManager.flush();
            publishEvent(
                    "scheduled-" + transfer.getId() + "-reminder-" + transfer.getNextExecutionAt().toEpochMilli(),
                    "corr-scheduled-" + transfer.getId(),
                    "TRANSFER_UPCOMING_REMINDER",
                    transfer,
                    "SCHEDULED",
                    "Upcoming scheduled transfer due at " + transfer.getNextExecutionAt(),
                    now
            );
            sent++;
        }
        return sent;
    }

    private int processAccountQueue(long accountId, Instant now) {
        int processed = 0;
        while (true) {
            ScheduledTransfer head = findNextPendingRetry(accountId);
            if (head != null) {
                if (!head.isDueAt(now)) {
                    // Le virement en tête attend encore sa prochaine fenêtre de retry (2 h) :
                    // les virements suivants sur ce compte restent en file d'attente.
                    break;
                }
                boolean queueCanAdvance = attemptExecution(head, now);
                processed++;
                if (!queueCanAdvance) {
                    break;
                }
                continue;
            }

            ScheduledTransfer nextDue = findNextDueScheduled(accountId, now);
            if (nextDue == null) {
                break;
            }
            if (!nextDue.getBeneficiary().isActiveAt(now)) {
                break;
            }
            boolean queueCanAdvance = attemptExecution(nextDue, now);
            processed++;
            if (!queueCanAdvance) {
                break;
            }
        }
        return processed;
    }

    /**
     * Tente le débit atomique du virement.
     *
     * @return {@code true} si la file du compte peut passer au virement suivant (succès ou rejet final RM-01),
     *         {@code false} si le virement reste en attente de retry.
     */
    private boolean attemptExecution(ScheduledTransfer transfer, Instant now) {
        try {
            long debitOperationId = debitService.debit(
                    transfer.getSourceAccount().getId(),
                    transfer.getAmount(),
                    transfer.getDescription()
            );
            transfer.recordSuccess(debitOperationId, now);
            entityManager.flush();

            publishEvent(
                    "scheduled-" + transfer.getId() + "-exec-" + transfer.getExecutionCount(),
                    "corr-scheduled-" + transfer.getId(),
                    "TRANSFER_EXECUTED",
                    transfer,
                    transfer.getStatus().name(),
                    "Scheduled transfer executed successfully",
                    now
            );
            checkLowBalanceAlert(transfer, debitOperationId, now);
            return true;
        } catch (InsufficientFundsException insufficientFunds) {
            boolean rejected = transfer.recordInsufficientFunds(now, insufficientFunds.getMessage());
            entityManager.flush();
            if (rejected) {
                publishEvent(
                        "scheduled-" + transfer.getId() + "-rejected-rm01",
                        "corr-scheduled-" + transfer.getId(),
                        "TRANSFER_REJECTED_INSUFFICIENT_FUNDS",
                        transfer,
                        ScheduledTransferStatus.REJECTED.name(),
                        transfer.getLastFailureReason(),
                        now
                );
                return true;
            }
            publishEvent(
                    "scheduled-" + transfer.getId() + "-retry-" + transfer.getRetryCount(),
                    "corr-scheduled-" + transfer.getId(),
                    "TRANSFER_RETRY_SCHEDULED",
                    transfer,
                    ScheduledTransferStatus.PENDING_RETRY.name(),
                    "Insufficient funds; retry #" + transfer.getRetryCount()
                            + " scheduled at " + transfer.getNextRetryAt(),
                    now
            );
            return false;
        }
    }

    private void checkLowBalanceAlert(ScheduledTransfer transfer, long debitOperationId, Instant now) {
        BankAccount refreshed = entityManager.find(BankAccount.class, transfer.getSourceAccount().getId());
        if (refreshed == null) {
            return;
        }
        BigDecimal remaining = refreshed.getBalance().getAmount();
        if (remaining.compareTo(transfer.getLowBalanceThreshold()) < 0) {
            publishEvent(
                    "low-balance-account-" + refreshed.getId() + "-op-" + debitOperationId,
                    "corr-scheduled-" + transfer.getId(),
                    "LOW_BALANCE_ALERT",
                    transfer,
                    "LOW_BALANCE",
                    "Account balance (" + remaining.toPlainString() + " " + refreshed.getBalance().getCurrency()
                            + ") fell below threshold " + transfer.getLowBalanceThreshold().toPlainString(),
                    now
            );
        }
    }

    private void publishEvent(
            String eventId,
            String correlationId,
            String eventType,
            ScheduledTransfer transfer,
            String status,
            String message,
            Instant now
    ) {
        if (eventPublisher == null) {
            return;
        }
        eventPublisher.publish(new TransferEventDto(
                eventId,
                correlationId,
                eventType,
                String.valueOf(transfer.getId()),
                String.valueOf(transfer.getClient().getId()),
                String.valueOf(transfer.getSourceAccount().getId()),
                String.valueOf(transfer.getBeneficiary().getId()),
                transfer.getAmount().getAmount(),
                transfer.getAmount().getCurrency().name(),
                status,
                message,
                now
        ));
    }

    private ScheduledTransfer findNextPendingRetry(long accountId) {
        List<ScheduledTransfer> list = entityManager.createQuery(
                        "SELECT s FROM ScheduledTransfer s "
                                + "WHERE s.sourceAccount.id = :accountId "
                                + "AND s.status = :status "
                                + "ORDER BY s.firstAttemptAt ASC, s.id ASC",
                        ScheduledTransfer.class
                )
                .setParameter("accountId", accountId)
                .setParameter("status", ScheduledTransferStatus.PENDING_RETRY)
                .setMaxResults(1)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    private ScheduledTransfer findNextDueScheduled(long accountId, Instant now) {
        List<ScheduledTransfer> list = entityManager.createQuery(
                        "SELECT s FROM ScheduledTransfer s "
                                + "WHERE s.sourceAccount.id = :accountId "
                                + "AND s.status = :status "
                                + "AND s.nextExecutionAt <= :now "
                                + "ORDER BY s.nextExecutionAt ASC, s.id ASC",
                        ScheduledTransfer.class
                )
                .setParameter("accountId", accountId)
                .setParameter("status", ScheduledTransferStatus.SCHEDULED)
                .setParameter("now", now)
                .setMaxResults(1)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    private ScheduledTransfer findForUpdate(long id) {
        ScheduledTransfer transfer = entityManager.find(ScheduledTransfer.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (transfer == null) {
            throw new TransferNotFoundException(id);
        }
        return transfer;
    }

    private ScheduledTransfer findTransfer(long id) {
        List<ScheduledTransfer> list = entityManager.createQuery(
                        "SELECT s FROM ScheduledTransfer s "
                                + "JOIN FETCH s.client "
                                + "JOIN FETCH s.sourceAccount "
                                + "JOIN FETCH s.beneficiary "
                                + "WHERE s.id = :id",
                        ScheduledTransfer.class
                )
                .setParameter("id", id)
                .getResultList();
        if (list.isEmpty()) {
            throw new TransferNotFoundException(id);
        }
        return list.get(0);
    }
}
