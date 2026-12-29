package ma.ensam.bankcore.core.dto.transfer;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.domain.entity.TransferRecurrence;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;
import java.time.Instant;

public record ScheduledTransferCreateDto(
        @NotNull @Positive Long clientId,
        @NotNull @Positive Long sourceAccountId,
        @NotNull @Positive Long beneficiaryId,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull MonetaryCurrency currency,
        @NotNull TransferRecurrence recurrence,
        @NotNull Instant scheduledAt,
        @NotBlank @Size(max = 80) String requester,
        @Size(max = 140) String description,
        @DecimalMin("0.00") BigDecimal lowBalanceThreshold
) {
}
