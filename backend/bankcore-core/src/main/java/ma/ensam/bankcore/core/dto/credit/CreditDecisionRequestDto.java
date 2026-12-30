package ma.ensam.bankcore.core.dto.credit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreditDecisionRequestDto(
        @NotBlank @Size(max = 80) String actor,
        boolean approved,
        @Size(max = 300) String comment
) {
}
