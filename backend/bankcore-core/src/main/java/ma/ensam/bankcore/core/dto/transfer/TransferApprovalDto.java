package ma.ensam.bankcore.core.dto.transfer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TransferApprovalDto(@NotBlank @Size(max = 80) String approver) {
}
