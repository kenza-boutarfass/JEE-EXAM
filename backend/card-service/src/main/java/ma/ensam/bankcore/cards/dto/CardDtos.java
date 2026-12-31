package ma.ensam.bankcore.cards.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.cards.domain.BankCard;
import ma.ensam.bankcore.cards.domain.CardStatus;
import ma.ensam.bankcore.cards.domain.CardTransaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class CardDtos {
    private CardDtos() {
    }

    public record CreateCardRequest(
            @NotNull @Positive Long clientId,
            @NotNull @Positive Long accountId,
            @NotBlank @Size(max = 120) String holderName,
            @NotNull @DecimalMin("100.00") BigDecimal weeklyLimit,
            @NotNull LocalDate expiryDate
    ) {
    }

    public record CardResponse(
            Long id,
            Long clientId,
            Long accountId,
            String maskedPan,
            String holderName,
            BigDecimal weeklyLimit,
            BigDecimal temporaryLimit,
            Instant temporaryLimitExpiresAt,
            LocalDate expiryDate,
            CardStatus status
    ) {
        public static CardResponse from(BankCard c) {
            return new CardResponse(
                    c.getId(),
                    c.getClientId(),
                    c.getAccountId(),
                    c.getMaskedPan(),
                    c.getHolderName(),
                    c.getWeeklyLimit(),
                    c.getTemporaryLimit(),
                    c.getTemporaryLimitExpiresAt(),
                    c.getExpiryDate(),
                    c.getStatus()
            );
        }
    }

    public record StatusUpdateRequest(@NotNull CardStatus status) {
    }

    public record TemporaryLimitRequest(
            @NotNull @DecimalMin("100.00") BigDecimal newTemporaryLimit,
            @Positive int durationHours
    ) {
    }

    public record PaymentAuthorizeRequest(
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank @Size(max = 3) String currency,
            @NotBlank @Size(max = 120) String merchantName,
            @NotBlank @Size(max = 3) String countryCode
    ) {
    }

    public record PaymentAuthorizeResponse(
            Long transactionId,
            Long cardId,
            boolean approved,
            String decisionCode,
            String message,
            BigDecimal weeklySpentAfter,
            BigDecimal effectiveWeeklyLimit,
            boolean temporaryIncreaseProposed,
            BigDecimal proposedTemporaryLimit,
            boolean expirationAlert
    ) {
    }

    public record CardTransactionResponse(
            Long id,
            Long cardId,
            BigDecimal amount,
            String currency,
            String merchantName,
            String countryCode,
            boolean approved,
            String decisionCode,
            Instant occurredAt
    ) {
        public static CardTransactionResponse from(CardTransaction tx) {
            return new CardTransactionResponse(
                    tx.getId(),
                    tx.getCardId(),
                    tx.getAmount(),
                    tx.getCurrency(),
                    tx.getMerchantName(),
                    tx.getCountryCode(),
                    tx.isApproved(),
                    tx.getDecisionCode(),
                    tx.getOccurredAt()
            );
        }
    }
}
