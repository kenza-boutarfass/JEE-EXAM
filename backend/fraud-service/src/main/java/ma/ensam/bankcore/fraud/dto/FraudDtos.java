package ma.ensam.bankcore.fraud.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import ma.ensam.bankcore.fraud.domain.FraudAlertStatus;

public final class FraudDtos {

    private FraudDtos() {
    }

    public record OperationAnalysisRequest(
            @NotBlank String operationRef,
            @NotNull Long clientId,
            Long cardId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            String currency,
            @NotBlank String countryCode,
            String merchantName,
            Instant occurredAt
    ) {
    }

    public record AnalysisResponse(
            Long operationId,
            String operationRef,
            int riskScore,
            boolean suspicious,
            String reason,
            FraudAlertResponse alert
    ) {
    }

    public record AlertTransitionRequest(
            @NotNull FraudAlertStatus targetStatus,
            @NotBlank String analystUsername,
            String comment
    ) {
    }

    public record FraudAlertResponse(
            Long id,
            Long operationId,
            String operationRef,
            Long clientId,
            Long cardId,
            FraudAlertStatus status,
            int riskScore,
            String reason,
            Instant detectedAt,
            Instant notifiedAt,
            Long notificationDelayMs,
            boolean preventiveCardBlocked,
            String analystUsername,
            String resolutionComment,
            Instant updatedAt
    ) {
    }
}
