package ma.ensam.bankcore.core.application;

import jakarta.ejb.EJB;
import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import ma.ensam.bankcore.core.application.exception.ApprovalRequiredException;
import ma.ensam.bankcore.core.application.exception.BeneficiaryNotActiveException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferCodeException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferRequestException;
import ma.ensam.bankcore.core.application.exception.InvalidTransferStateException;
import ma.ensam.bankcore.core.application.exception.TransferBlockedException;
import ma.ensam.bankcore.core.application.exception.TransferLimitExceededException;
import ma.ensam.bankcore.core.domain.exception.InsufficientFundsException;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.dto.transfer.TransferAmountDto;
import ma.ensam.bankcore.core.dto.transfer.TransferDraftCreateDto;
import ma.ensam.bankcore.core.dto.transfer.TransferDraftResponseDto;

import java.io.Serializable;
import java.security.SecureRandom;
import java.util.Objects;

/**
 * Conversation F-07 : compte source → bénéficiaire → montant → récapitulatif →
 * code simulé → validation(s) éventuelle(s). L'état de conversation est porté
 * par le SFSB et conservé côté HTTP dans la session servlet par TransferResource.
 */
@Stateful
public class TransferWorkflowBean implements Serializable {
    private static final SecureRandom CODE_GENERATOR = new SecureRandom();

    @EJB
    private TransferServiceBean transferService;

    private ClockProvider clock = new ClockProvider();

    private Long clientId;
    private Long draftId;
    private int step;

    public TransferWorkflowBean() {
    }

    TransferWorkflowBean(TransferServiceBean transferService, ClockProvider clock) {
        this.transferService = Objects.requireNonNull(transferService, "transferService is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    public TransferDraftResponseDto start(TransferDraftCreateDto request) {
        if (draftId != null && step < 5) {
            throw new InvalidTransferStateException("Finish or cancel the active transfer before starting another");
        }
        TransferDraftResponseDto draft = transferService.createDraft(
                request.clientId(),
                request.sourceAccountId(),
                request.requester()
        );
        this.clientId = draft.clientId();
        this.draftId = draft.id();
        this.step = 1;
        return draft;
    }

    public TransferDraftResponseDto chooseBeneficiary(long beneficiaryId) {
        requireStep(1);
        TransferDraftResponseDto draft = transferService.setBeneficiary(requireDraft(), beneficiaryId);
        step = 2;
        return draft;
    }

    public TransferDraftResponseDto defineAmount(TransferAmountDto request) {
        requireStep(2);
        String code = generateCode();
        String simulatedCode = request.simulateSms() ? code : null;
        TransferDraftResponseDto draft = transferService.setAmount(
                requireDraft(),
                new Money(request.amount(), request.currency()),
                code,
                request.description(),
                simulatedCode
        );
        step = 3;
        return draft;
    }

    public Long currentDraftId() {
        return draftId;
    }

    public TransferDraftResponseDto summary() {
        if (step < 3) {
            throw new InvalidTransferStateException("Transfer is not ready for summary yet");
        }
        return transferService.getDraft(requireDraft());
    }

    public TransferDraftResponseDto confirm(String code) {
        if (step < 3) {
            throw new InvalidTransferStateException("Transfer is not ready for confirmation yet");
        }
        TransferCodeResult result = transferService.attemptCode(requireDraft(), code);
        if (!result.accepted()) {
            throwFailure(result);
        }
        step = 5;
        return result.transfer();
    }

    public TransferDraftResponseDto approve(String approver) {
        requireOwner();
        TransferDraftResponseDto draft = transferService.addApproval(requireDraft(), approver);
        step = 5;
        return draft;
    }

    @Remove
    public TransferDraftResponseDto cancel() {
        TransferDraftResponseDto cancelled = transferService.cancel(requireDraft());
        clear();
        return cancelled;
    }

    @Remove
    public void close() {
        clear();
    }

    private void throwFailure(TransferCodeResult result) {
        switch (result.errorCode()) {
            case "INVALID_TRANSFER_CODE" -> throw new InvalidTransferCodeException(result.remainingAttempts());
            case "TRANSFER_BLOCKED" -> throw new TransferBlockedException(result.blockedUntil());
            case "BENEFICIARY_NOT_ACTIVE" -> throw new BeneficiaryNotActiveException(result.errorMessage());
            case "TRANSFER_LIMIT_EXCEEDED" -> throw new TransferLimitExceededException(result.errorMessage());
            case "INSUFFICIENT_FUNDS" -> throw new InsufficientFundsException();
            case "APPROVAL_REQUIRED" -> throw new ApprovalRequiredException(result.errorMessage());
            default -> throw new InvalidTransferRequestException(result.errorMessage());
        }
    }

    private long requireDraft() {
        requireOwner();
        return draftId;
    }

    private void requireOwner() {
        if (draftId == null || clientId == null) {
            throw new InvalidTransferStateException("No active transfer conversation");
        }
    }

    private void requireStep(int expected) {
        requireOwner();
        if (step != expected) {
            throw new InvalidTransferStateException(
                    "Expected transfer step " + expected + " but conversation is at step " + step
            );
        }
    }

    private void clear() {
        clientId = null;
        draftId = null;
        step = 0;
    }

    private static String generateCode() {
        return String.valueOf(100000 + CODE_GENERATOR.nextInt(900000));
    }
}
