package ma.ensam.bankcore.cards.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "card_transactions",
        indexes = @Index(name = "idx_card_tx_card_time", columnList = "card_id, occurred_at")
)
public class CardTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_id", nullable = false)
    private Long cardId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "merchant_name", nullable = false, length = 120)
    private String merchantName;

    @Column(name = "country_code", nullable = false, length = 3)
    private String countryCode;

    @Column(name = "approved", nullable = false)
    private boolean approved;

    @Column(name = "decision_code", nullable = false, length = 40)
    private String decisionCode;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected CardTransaction() {
    }

    public CardTransaction(
            Long cardId,
            BigDecimal amount,
            String currency,
            String merchantName,
            String countryCode,
            boolean approved,
            String decisionCode,
            Instant occurredAt
    ) {
        this.cardId = Objects.requireNonNull(cardId);
        this.amount = Objects.requireNonNull(amount);
        this.currency = Objects.requireNonNull(currency);
        this.merchantName = Objects.requireNonNull(merchantName);
        this.countryCode = Objects.requireNonNull(countryCode).toUpperCase();
        this.approved = approved;
        this.decisionCode = Objects.requireNonNull(decisionCode);
        this.occurredAt = Objects.requireNonNull(occurredAt);
    }

    public Long getId() { return id; }
    public Long getCardId() { return cardId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getMerchantName() { return merchantName; }
    public String getCountryCode() { return countryCode; }
    public boolean isApproved() { return approved; }
    public String getDecisionCode() { return decisionCode; }
    public Instant getOccurredAt() { return occurredAt; }
}
