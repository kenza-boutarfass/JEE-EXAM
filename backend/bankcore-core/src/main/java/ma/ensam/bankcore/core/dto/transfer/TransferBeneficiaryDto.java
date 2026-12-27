package ma.ensam.bankcore.core.dto.transfer;

import jakarta.validation.constraints.NotNull;

public record TransferBeneficiaryDto(@NotNull Long beneficiaryId) {
}
