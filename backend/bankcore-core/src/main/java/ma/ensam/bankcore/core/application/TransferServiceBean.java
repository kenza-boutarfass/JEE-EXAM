package ma.ensam.bankcore.core.application;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.application.messaging.TransferEventPublisher;
import ma.ensam.bankcore.core.application.exception.ApprovalRequiredException;
import ma.ensam.bankcore.core.application.exception.BankAccountNotFoundException;
import ma.ensam.bankcore.core.application.exception.BeneficiaryNotActiveException;
import ma.ensam.bankcore.core.application.exception.ClientNotActiveException;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferCodeException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferRequestException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferStateException;
import ma.ensam.bankcore.core.application.exception.TransferBlockedException;
import ma.ensam.bankcore.core.application.exception.TransferLimitExceededException;
import ma.ensam.bankcore.core.application.exception.TransferNotFoundException;
import ma.ensam.bankcore.core.domain.entity.AccountStatus;
import ma.ensam.bankcore.core.domain.entity.BankAccount;
import ma.ensam.bankcore.core.domain.entity.Beneficiary;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.ClientStatus;
import ma.ensam.bankcore.core.domain.entity.TransferApproval;
import ma.ensam.bankcore.core.domain.entity.TransferDraft;
import ma.ensam.bankcore.core.domain.entity.TransferSecurityBlock;
import ma.ensam.bankcore.core.domain.entity.TransferStatus;
import ma.ensam.bankcore.core.domain.exception.InsufficientFundsException;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;
import ma.ensam.bankcore.core.dto.transfer.TransferDraftResponseDto;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Exécution atomique des virements externes et règles RM-06/RM-07.
 * Le débit passe toujours par {@link AccountDebitServiceBean} sous verrou
 * pessimiste, dans la même transaction JTA que l'écriture du brouillon.
 */
@Stateless
public class TransferServiceBean {
    public static final int REQUIRED_APPROVALS = 2;
    private static final Duration BLOCK_DURATION = Duration.ofHours(24);
    private static final BigDecimal DAILY_EXTERNAL_LIMIT_MAD =
            new BigDecimal(TransferDraft.DAILY_EXTERNAL_LIMIT);

    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    @EJB
    private TransferEventPublisher eventPublisher;

    @EJB
    private AccountDebitServiceBean debitService;

    private ClockProvider clock = new ClockProvider();

    public TransferServiceBean() {
    }

    TransferServiceBean(EntityManager entityManager, AccountDebitServiceBean debitService, ClockProvider clock) {
        this(entityManager, debitService, clock, event -> {
        });
    }

    TransferServiceBean(
            EntityManager entityManager,
            AccountDebitServiceBean debitService,
            ClockProvider clock,
            TransferEventPublisher eventPublisher
    ) {
        this.entityManager = Objects.requireNonNull(entityManager, "entityManager is required");
        this.debitService = Objects.requireNonNull(debitService, "debitService is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher is required");
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public TransferDraftResponseDto createDraft(long clientId, long sourceAccountId, String requester) {
        Client client = entityManager.find(Client.class, clientId);
        if (client == null) {
            throw new ClientNotFoundException(clientId);
        }
        if (client.getStatus() != ClientStatus.ACTIVE) {
            throw new ClientNotActiveException(clientId);
        }
        BankAccount account = entityManager.find(BankAccount.class, sourceAccountId);
        if (account == null) {
            throw new BankAccountNotFoundException(sourceAccountId);
        }
        if (!account.getOwner().getId().equals(clientId)) {
            throw new InvalidTransferRequestException("Source account does not belong to the client");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidTransferRequestException("Source account is not active");
        }
        TransferDraft draft = new TransferDraft(client, account, requester);
        entityManager.persist(draft);
        entityManager.flush();
        return response(draft, null);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public TransferDraftResponseDto setBeneficiary(long draftId, long beneficiaryId) {
        TransferDraft draft = findForUpdate(draftId);
        draft.requireStatus(TransferStatus.DRAFT);
        Beneficiary beneficiary = entityManager.find(Beneficiary.class, beneficiaryId);
        if (beneficiary == null || !beneficiary.getClient().getId().equals(draft.getClient().getId())) {
            throw new InvalidTransferRequestException("Beneficiary does not belong to the transfer's client");
        }
        draft.setBeneficiary(beneficiary);
        entityManager.flush();
        return response(draft, null);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public TransferDraftResponseDto setAmount(
            long draftId,
            Money amount,
            String confirmationCode,
            String description,
            String simulatedConfirmationCode
    ) {
        TransferDraft draft = findForUpdate(draftId);
        draft.requireStatus(TransferStatus.DRAFT);
        if (draft.getBeneficiary() == null) {
            throw new InvalidTransferRequestException("Select a beneficiary before setting the amount");
        }
        if (amount.getCurrency() != MonetaryCurrency.MAD) {
            throw new InvalidTransferRequestException(
                    "External transfers are only supported in MAD (daily limit is expressed in MAD)"
            );
        }
        draft.setAmount(amount, confirmationCode, description);
        entityManager.flush();
        return response(draft, simulatedConfirmationCode);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public TransferDraftResponseDto getDraft(long draftId) {
        return response(findDraft(draftId), null);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public TransferSecurityBlock getSecurityBlock(long clientId) {
        return entityManager.find(TransferSecurityBlock.class, clientId);
    }

    /**
     * REQUIRES_NEW : le compteur de codes erronés et le blocage de 24 h doivent
     * être commités même lorsque le workflow renvoie ensuite une erreur HTTP.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public TransferCodeResult attemptCode(long draftId, String code) {
        Instant now = clock.now();
        TransferDraft draft = findForUpdate(draftId);
        TransferSecurityBlock block = activeBlock(draft.getClient().getId(), now);
        if (block != null) {
            if (draft.getStatus() != TransferStatus.EXECUTED && draft.getStatus() != TransferStatus.REJECTED) {
                draft.markRejected("Online transfers blocked for 24 hours after more than three wrong codes");
                entityManager.flush();
            }
            return TransferCodeResult.failure(
                    response(draft, null),
                    "TRANSFER_BLOCKED",
                    "Online transfers are blocked until " + block.getBlockedUntil(),
                    0,
                    true,
                    block.getBlockedUntil()
            );
        }
        draft.requireStatus(TransferStatus.AWAITING_CODE);

        try {
            draft.verifyCode(code);
        } catch (InvalidTransferCodeException wrongCode) {
            draft.recordWrongCode();
            entityManager.flush();
            if (draft.isCodeBlockThresholdReached()) {
                Instant blockedUntil = upsertBlock(
                        draft.getClient(),
                        now,
                        "More than three wrong confirmation codes"
                );
                return TransferCodeResult.failure(
                        response(draft, null),
                        "TRANSFER_BLOCKED",
                        "Online transfers are blocked until " + blockedUntil,
                        0,
                        true,
                        blockedUntil
                );
            }
            return TransferCodeResult.failure(
                    response(draft, null),
                    "INVALID_TRANSFER_CODE",
                    wrongCode.getMessage(),
                    TransferDraft.MAX_WRONG_CODES - draft.getFailedCodeAttempts(),
                    false,
                    null
            );
        }

        try {
            if (draft.getBeneficiary() == null) {
                throw new InvalidTransferRequestException("Beneficiary is required");
            }
            if (!draft.getBeneficiary().isActiveAt(now)) {
                throw new BeneficiaryNotActiveException(
                        "Beneficiary is not active yet (available from " + draft.getBeneficiary().getActiveAt() + ")"
                );
            }
            if (draft.isHighValue()
                    && countDistinctApprovals(draftId, draft.getRequester()) < REQUIRED_APPROVALS) {
                draft.markAwaitingApprovals();
                entityManager.flush();
                return TransferCodeResult.success(response(draft, null));
            }
            executeTransfer(draft, now);
            return TransferCodeResult.success(response(draft, null));
        } catch (TransferLimitExceededException limitExceeded) {
            draft.markRejected(limitExceeded.getMessage());
            entityManager.flush();
            return TransferCodeResult.failure(
                    response(draft, null),
                    "TRANSFER_LIMIT_EXCEEDED",
                    limitExceeded.getMessage(),
                    0,
                    false,
                    null
            );
        } catch (BeneficiaryNotActiveException inactive) {
            return TransferCodeResult.failure(
                    response(draft, null),
                    "BENEFICIARY_NOT_ACTIVE",
                    inactive.getMessage(),
                    0,
                    false,
                    null
            );
        } catch (InsufficientFundsException insufficientFunds) {
            return TransferCodeResult.failure(
                    response(draft, null),
                    "INSUFFICIENT_FUNDS",
                    insufficientFunds.getMessage(),
                    0,
                    false,
                    null
            );
        } catch (InvalidTransferRequestException invalid) {
            return TransferCodeResult.failure(
                    response(draft, null),
                    "INVALID_TRANSFER_REQUEST",
                    invalid.getMessage(),
                    0,
                    false,
                    null
            );
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public TransferDraftResponseDto addApproval(long draftId, String approver) {
        Instant now = clock.now();
        TransferDraft draft = findForUpdate(draftId);
        draft.requireStatus(TransferStatus.AWAITING_APPROVALS);
        TransferSecurityBlock block = activeBlock(draft.getClient().getId(), now);
        if (block != null) {
            draft.markRejected("Online transfers blocked for 24 hours after more than three wrong codes");
            entityManager.flush();
            throw new TransferBlockedException(block.getBlockedUntil());
        }
        String normalized = Objects.requireNonNull(approver, "approver is required").trim();
        if (normalized.isEmpty() || normalized.length() > 80) {
            throw new InvalidTransferRequestException("Approver must be non-blank and at most 80 characters");
        }
        if (normalized.equalsIgnoreCase(draft.getRequester().trim())) {
            throw new InvalidTransferRequestException("Requester cannot approve their own transfer");
        }
        Long duplicates = entityManager.createQuery(
                        "SELECT COUNT(a) FROM TransferApproval a "
                                + "WHERE a.transfer.id = :draftId AND LOWER(a.approver) = :approver",
                        Long.class
                )
                .setParameter("draftId", draftId)
                .setParameter("approver", normalized.toLowerCase(Locale.ROOT))
                .getSingleResult();
        if (duplicates > 0) {
            throw new InvalidTransferRequestException("This approver has already validated this transfer");
        }
        entityManager.persist(new TransferApproval(draft, normalized));
        entityManager.flush();

        if (countDistinctApprovals(draftId, draft.getRequester()) >= REQUIRED_APPROVALS) {
            executeTransfer(draft, now);
        }
        return response(draft, null);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public TransferDraftResponseDto cancel(long draftId) {
        TransferDraft draft = findForUpdate(draftId);
        if (draft.getStatus() == TransferStatus.EXECUTED) {
            throw new InvalidTransferStateException("An executed transfer cannot be cancelled");
        }
        draft.markRejected("Cancelled by the requester");
        entityManager.flush();
        return response(draft, null);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void executeTransferRetry(long draftId) {
        TransferDraft draft = findForUpdate(draftId);
        executeTransfer(draft, clock.now());
    }

    private void executeTransfer(TransferDraft draft, Instant now) {
        Beneficiary beneficiary = draft.getBeneficiary();
        if (beneficiary == null) {
            throw new InvalidTransferRequestException("Beneficiary is required");
        }
        if (!beneficiary.isActiveAt(now)) {
            throw new BeneficiaryNotActiveException("Beneficiary is not active yet");
        }
        Money amount = draft.getAmount();
        if (amount == null || !amount.isPositive()) {
            throw new InvalidTransferRequestException("Transfer amount must be positive");
        }
        if (amount.getCurrency() != MonetaryCurrency.MAD) {
            throw new InvalidTransferRequestException("External transfers are only supported in MAD");
        }
        if (draft.isHighValue()
                && countDistinctApprovals(draft.getId(), draft.getRequester()) < REQUIRED_APPROVALS) {
            throw new ApprovalRequiredException("Transfers above 50 000 MAD require two distinct approvals");
        }
        if (!draft.isHighValue()) {
            BigDecimal dailyTotal = dailyExecutedTotal(draft.getClient().getId(), now);
            if (dailyTotal.add(amount.getAmount()).compareTo(DAILY_EXTERNAL_LIMIT_MAD) > 0) {
                throw new TransferLimitExceededException(
                        "Daily external transfer limit of 20 000.00 MAD exceeded (already used: "
                                + dailyTotal.toPlainString() + " MAD)"
                );
            }
        }
        long debitOperationId = debitService.debit(
                draft.getSourceAccount().getId(),
                amount,
                draft.getDescription()
        );
        draft.markExecuted(debitOperationId, now);
        entityManager.flush();

        if (eventPublisher != null) {
            eventPublisher.publish(new TransferEventDto(
                    "transfer-" + draft.getId() + "-EXECUTED",
                    "corr-transfer-" + draft.getId(),
                    "TRANSFER_EXECUTED",
                    String.valueOf(draft.getId()),
                    String.valueOf(draft.getClient().getId()),
                    String.valueOf(draft.getSourceAccount().getId()),
                    String.valueOf(beneficiary.getId()),
                    amount.getAmount(),
                    amount.getCurrency().name(),
                    "EXECUTED",
                    "Transfer executed successfully",
                    now
            ));
        }
    }

    private BigDecimal dailyExecutedTotal(long clientId, Instant now) {
        LocalDate day = now.atZone(ZoneOffset.UTC).toLocalDate();
        Instant start = day.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = day.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        BigDecimal total = entityManager.createQuery(
                        "SELECT COALESCE(SUM(d.amount), 0) FROM TransferDraft d "
                                + "WHERE d.client.id = :clientId AND d.status = :status "
                                + "AND d.executedAt >= :start AND d.executedAt < :end",
                        BigDecimal.class
                )
                .setParameter("clientId", clientId)
                .setParameter("status", TransferStatus.EXECUTED)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
        return total == null ? BigDecimal.ZERO : total;
    }

    private int countDistinctApprovals(long draftId, String requester) {
        List<String> approvers = entityManager.createQuery(
                        "SELECT DISTINCT a.approver FROM TransferApproval a WHERE a.transfer.id = :draftId",
                        String.class
                )
                .setParameter("draftId", draftId)
                .getResultList();
        String normalizedRequester = requester.trim().toLowerCase(Locale.ROOT);
        return (int) approvers.stream()
                .map(approver -> approver.trim().toLowerCase(Locale.ROOT))
                .filter(approver -> !approver.equals(normalizedRequester))
                .distinct()
                .count();
    }

    private TransferSecurityBlock activeBlock(long clientId, Instant now) {
        TransferSecurityBlock block = entityManager.find(TransferSecurityBlock.class, clientId);
        return block != null && block.isActiveAt(now) ? block : null;
    }

    private Instant upsertBlock(Client client, Instant now, String reason) {
        Instant blockedUntil = now.plus(BLOCK_DURATION);
        TransferSecurityBlock block = entityManager.find(TransferSecurityBlock.class, client.getId());
        if (block == null) {
            entityManager.persist(new TransferSecurityBlock(client, blockedUntil, reason, now));
        } else {
            block.renew(blockedUntil, reason, now);
        }
        entityManager.flush();
        return blockedUntil;
    }

    private TransferDraft findForUpdate(long draftId) {
        TransferDraft draft = entityManager.find(TransferDraft.class, draftId, LockModeType.PESSIMISTIC_WRITE);
        if (draft == null) {
            throw new TransferNotFoundException(draftId);
        }
        return draft;
    }

    private TransferDraft findDraft(long draftId) {
        List<TransferDraft> drafts = entityManager.createQuery(
                        "SELECT d FROM TransferDraft d "
                                + "LEFT JOIN FETCH d.beneficiary "
                                + "JOIN FETCH d.client "
                                + "JOIN FETCH d.sourceAccount "
                                + "WHERE d.id = :draftId",
                        TransferDraft.class
                )
                .setParameter("draftId", draftId)
                .getResultList();
        if (drafts.isEmpty()) {
            throw new TransferNotFoundException(draftId);
        }
        return drafts.get(0);
    }

    private TransferDraftResponseDto response(TransferDraft draft, String simulatedConfirmationCode) {
        int approvals = draft.getId() == null
                ? 0
                : countDistinctApprovals(draft.getId(), draft.getRequester());
        Long clientId = draft.getClient() == null ? null : draft.getClient().getId();
        TransferSecurityBlock block = clientId == null
                ? null
                : entityManager.find(TransferSecurityBlock.class, clientId);
        return TransferDraftResponseDto.from(draft, approvals, block, clock.now(), simulatedConfirmationCode);
    }
}
