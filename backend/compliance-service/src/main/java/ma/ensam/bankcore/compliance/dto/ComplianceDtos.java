package ma.ensam.bankcore.compliance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import ma.ensam.bankcore.compliance.domain.KycStatus;
import ma.ensam.bankcore.compliance.domain.ScoringStatus;

public final class ComplianceDtos {

    private ComplianceDtos() {
    }

    public record KycRequest(
            @NotNull Long clientId,
            @NotBlank String cin,
            @NotBlank String fullName,
            boolean identityDocumentProvided,
            boolean proofOfAddressProvided,
            boolean incomeProofProvided
    ) {
    }

    public record KycResponse(
            Long id,
            Long clientId,
            String cin,
            String fullName,
            KycStatus status,
            String missingItems,
            Instant verifiedAt
    ) {
    }

    public record CreditScoringRequest(
            @NotBlank String creditRequestRef,
            @NotNull Long clientId,
            @NotBlank String cin,
            @NotNull @DecimalMin("0.01") BigDecimal requestedAmount,
            @NotNull @DecimalMin("0.00") BigDecimal existingExposure
    ) {
    }

    public record CreditScoringResponse(
            Long id,
            String creditRequestRef,
            Long clientId,
            String cin,
            BigDecimal requestedAmount,
            BigDecimal existingExposure,
            Integer centralBankScore,
            Boolean blacklisted,
            BigDecimal maxAllowedExposure,
            String centralBankRef,
            ScoringStatus status,
            String decisionReason,
            int retryCount,
            Instant lastCheckedAt
    ) {
    }
}
