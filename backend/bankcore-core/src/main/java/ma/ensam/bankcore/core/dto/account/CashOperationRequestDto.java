package ma.ensam.bankcore.core.dto.account;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;

/**
 * Requête de dépôt ou retrait en agence par un CAISSIER (section 4 du cahier des charges).
 */
public record CashOperationRequestDto(
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull MonetaryCurrency currency,
        @Size(max = 140) String description
) {
}
