package ma.ensam.bankcore.core.dto.transfer;

import ma.ensam.bankcore.core.domain.entity.ScheduledTransfer;
import ma.ensam.bankcore.core.domain.entity.ScheduledTransferStatus;
import ma.ensam.bankcore.core.domain.entity.TransferRecurrence;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;
import java.time.Instant;

public record ScheduledTransferResponseDto(
        Long id,
        Long clientId,
        Long sourceAccountId,
        Long beneficiaryId,
        BigDecimal amount,
        MonetaryCurrency currency,
        TransferRecurrence recurrence,
        ScheduledTransferStatus status,
        String requester,
        String description,
        Instant scheduledAt,
        Instant nextExecutionAt,
        Instant firstAttemptAt,
        Instant nextRetryAt,
        int retryCount,
        String lastFailureReason,
        Long lastDebitOperationId,
        Instant lastExecutedAt,
        Instant reminderSentAt,
        int executionCount,
        BigDecimal lowBalanceThreshold
) {
    public static ScheduledTransferResponseDto from(ScheduledTransfer transfer) {
        return new ScheduledTransferResponseDto(
                transfer.getId(),
                transfer.getClient().getId(),
                transfer.getSourceAccount().getId(),
                transfer.getBeneficiary().getId(),
                transfer.getAmount().getAmount(),
                transfer.getAmount().getCurrency(),
                transfer.getRecurrence(),
                transfer.getStatus(),
                transfer.getRequester(),
                transfer.getDescription(),
                transfer.getScheduledAt(),
                transfer.getNextExecutionAt(),
                transfer.getFirstAttemptAt(),
                transfer.getNextRetryAt(),
                transfer.getRetryCount(),
                transfer.getLastFailureReason(),
                transfer.getLastDebitOperationId(),
                transfer.getLastExecutedAt(),
                transfer.getReminderSentAt(),
                transfer.getExecutionCount(),
                transfer.getLowBalanceThreshold()
        );
    }
}
