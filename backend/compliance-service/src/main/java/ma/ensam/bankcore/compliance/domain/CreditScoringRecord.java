package ma.ensam.bankcore.compliance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "credit_scoring_records")
public class CreditScoringRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "credit_request_ref", nullable = false, unique = true, length = 80)
    private String creditRequestRef;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(nullable = false, length = 32)
    private String cin;

    @Column(name = "requested_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal requestedAmount;

    @Column(name = "existing_exposure", nullable = false, precision = 19, scale = 2)
    private BigDecimal existingExposure;

    @Column(name = "central_bank_score")
    private Integer centralBankScore;

    @Column(name = "blacklisted")
    private Boolean blacklisted;

    @Column(name = "max_allowed_exposure", precision = 19, scale = 2)
    private BigDecimal maxAllowedExposure;

    @Column(name = "central_bank_ref", length = 64)
    private String centralBankRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 36)
    private ScoringStatus status;

    @Column(name = "decision_reason", nullable = false, length = 300)
    private String decisionReason;

    @Column(name = "retry_count", nullable = false)
    private int retryCount;

    @Column(name = "last_checked_at", nullable = false)
    private Instant lastCheckedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.lastCheckedAt == null) {
            this.lastCheckedAt = now;
        }
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCreditRequestRef() {
        return creditRequestRef;
    }

    public void setCreditRequestRef(String creditRequestRef) {
        this.creditRequestRef = creditRequestRef;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public void setRequestedAmount(BigDecimal requestedAmount) {
        this.requestedAmount = requestedAmount;
    }

    public BigDecimal getExistingExposure() {
        return existingExposure;
    }

    public void setExistingExposure(BigDecimal existingExposure) {
        this.existingExposure = existingExposure;
    }

    public Integer getCentralBankScore() {
        return centralBankScore;
    }

    public void setCentralBankScore(Integer centralBankScore) {
        this.centralBankScore = centralBankScore;
    }

    public Boolean getBlacklisted() {
        return blacklisted;
    }

    public void setBlacklisted(Boolean blacklisted) {
        this.blacklisted = blacklisted;
    }

    public BigDecimal getMaxAllowedExposure() {
        return maxAllowedExposure;
    }

    public void setMaxAllowedExposure(BigDecimal maxAllowedExposure) {
        this.maxAllowedExposure = maxAllowedExposure;
    }

    public String getCentralBankRef() {
        return centralBankRef;
    }

    public void setCentralBankRef(String centralBankRef) {
        this.centralBankRef = centralBankRef;
    }

    public ScoringStatus getStatus() {
        return status;
    }

    public void setStatus(ScoringStatus status) {
        this.status = status;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public void setDecisionReason(String decisionReason) {
        this.decisionReason = decisionReason;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public Instant getLastCheckedAt() {
        return lastCheckedAt;
    }

    public void setLastCheckedAt(Instant lastCheckedAt) {
        this.lastCheckedAt = lastCheckedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
