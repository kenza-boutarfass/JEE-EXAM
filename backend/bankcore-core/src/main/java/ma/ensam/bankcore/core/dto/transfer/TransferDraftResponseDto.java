package ma.ensam.bankcore.core.dto.transfer;

import ma.ensam.bankcore.core.domain.entity.TransferDraft;
import ma.ensam.bankcore.core.domain.entity.TransferSecurityBlock;
import ma.ensam.bankcore.core.domain.entity.TransferStatus;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferDraftResponseDto(
        Long id,
        Long clientId,
        Long sourceAccountId,
        Long beneficiaryId,
        BigDecimal amount,
        MonetaryCurrency currency,
        TransferStatus status,
        String requester,
        int failedCodeAttempts,
        String rejectionReason,
        String description,
        Long debitOperationId,
        Instant createdAt,
        Instant executedAt,
        int approvalCount,
        boolean blocked,
        Instant blockedUntil,
        String simulatedConfirmationCode
) {
    public static TransferDraftResponseDto from(
            TransferDraft draft,
            int approvalCount,
            TransferSecurityBlock block,
            Instant evaluatedAt,
            String simulatedConfirmationCode
    ) {
        return new TransferDraftResponseDto(
                draft.getId(),
                draft.getClient().getId(),
                draft.getSourceAccount().getId(),
                draft.getBeneficiary() == null ? null : draft.getBeneficiary().getId(),
                draft.getAmount() == null ? null : draft.getAmount().getAmount(),
                draft.getAmount() == null ? null : draft.getAmount().getCurrency(),
                draft.getStatus(),
                draft.getRequester(),
                draft.getFailedCodeAttempts(),
                draft.getRejectionReason(),
                draft.getDescription(),
                draft.getDebitOperationId(),
                draft.getCreatedAt(),
                draft.getExecutedAt(),
                approvalCount,
                block != null && block.isActiveAt(evaluatedAt),
                block == null ? null : block.getBlockedUntil(),
                simulatedConfirmationCode
        );
    }
}
