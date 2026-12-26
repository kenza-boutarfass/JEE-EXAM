package ma.ensam.bankcore.core.dto.beneficiary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BeneficiaryRequestDto(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 100) String bankName,
        @NotBlank @Size(max = 34) String accountNumber
) {
}
