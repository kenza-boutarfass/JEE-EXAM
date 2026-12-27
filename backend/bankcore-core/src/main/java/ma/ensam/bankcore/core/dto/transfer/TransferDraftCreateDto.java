package ma.ensam.bankcore.core.dto.transfer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TransferDraftCreateDto(
        @NotNull Long clientId,
        @NotNull Long sourceAccountId,
        @NotBlank @Size(max = 80) String requester
) {
}
