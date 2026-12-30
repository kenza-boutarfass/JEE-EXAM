package ma.ensam.bankcore.core.dto.credit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreditOverrideRequestDto(
        @NotBlank @Size(max = 80) String director,
        @NotBlank @Size(max = 300) String justification
) {
}
