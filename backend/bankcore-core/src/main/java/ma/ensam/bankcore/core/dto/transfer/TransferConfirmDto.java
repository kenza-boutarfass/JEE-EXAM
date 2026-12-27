package ma.ensam.bankcore.core.dto.transfer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TransferConfirmDto(@NotBlank @Size(max = 6) String code) {
}
