package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.application.exception.InvalidCreditRequestException;
import ma.ensam.bankcore.core.application.exception.InvalidCreditStateException;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Demande de crédit (F-12, F-13, F-14) soumise à la règle RM-02 :
 * - endettement <= 40 % : parcours normal (conseiller -> directeur -> analyste)
 * - 40 % < endettement <= 45 % : bloqué, dérogation directeur avec justification obligatoire + alerte analyste
 * - endettement > 45 % : refus définitif
 */
@Entity
@Table(
        name = "credit_applications",
        indexes = {
                @Index(name = "idx_credit_applications_client_status", columnList = "client_id, status")
        }
)
public class CreditApplication {
    public static final BigDecimal STANDARD_DEBT_LIMIT_PERCENT = new BigDecimal("40.0000");
    public static final BigDecimal DIRECTOR_OVERRIDE_LIMIT_PERCENT = new BigDecimal("45.0000");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @NotNull
    @Column(name = "principal_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal principalAmount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false, length = 3)
    private MonetaryCurrency currency;

    @Column(name = "duration_months", nullable = false)
    private int durationMonths;

    @NotNull
    @Column(name = "annual_rate_percent", nullable = false, precision = 7, scale = 4)
    private BigDecimal annualRatePercent;

    @NotNull
    @Column(name = "monthly_installment", nullable = false, precision = 19, scale = 2)
    private BigDecimal monthlyInstallment;

    @NotNull
    @Column(name = "total_interest", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalInterest;

    @NotNull
    @Column(name = "total_repayment", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalRepayment;

    @NotNull
    @Column(name = "existing_monthly_debt", nullable = false, precision = 19, scale = 2)
    private BigDecimal existingMonthlyDebt;

    @NotNull
    @Column(name = "monthly_income_snapshot", nullable = false, precision = 19, scale = 2)
    private BigDecimal monthlyIncomeSnapshot;

    @NotNull
    @Column(name = "debt_ratio_percent", nullable = false, precision = 7, scale = 4)
    private BigDecimal debtRatioPercent;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private CreditApplicationStatus status;

    @NotBlank
    @Size(max = 80)
    @Column(name = "requester", nullable = false, length = 80)
    private String requester;

    @Size(max = 160)
    @Column(name = "purpose", length = 160)
    private String purpose;

    @Column(name = "override_applied", nullable = false)
    private boolean overrideApplied;

    @Size(max = 80)
    @Column(name = "override_by", length = 80)
    private String overrideBy;

    @Size(max = 300)
    @Column(name = "override_justification", length = 300)
    private String overrideJustification;

    @Column(name = "analyst_alerted", nullable = false)
    private boolean analystAlerted;

    @Size(max = 200)
    @Column(name = "rejection_reason", length = 200)
    private String rejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected CreditApplication() {
    }

    public CreditApplication(
            Client client,
            BigDecimal principalAmount,
            MonetaryCurrency currency,
            int durationMonths,
            BigDecimal annualRatePercent,
            BigDecimal monthlyInstallment,
            BigDecimal totalInterest,
            BigDecimal totalRepayment,
            BigDecimal existingMonthlyDebt,
            BigDecimal monthlyIncomeSnapshot,
            BigDecimal debtRatioPercent,
            CreditApplicationStatus initialStatus,
            String requester,
            String purpose,
            String rejectionReason
    ) {
        this.client = Objects.requireNonNull(client, "client is required");
        this.principalAmount = Objects.requireNonNull(principalAmount, "principalAmount is required");
        this.currency = Objects.requireNonNull(currency, "currency is required");
        this.durationMonths = durationMonths;
        this.annualRatePercent = Objects.requireNonNull(annualRatePercent, "annualRatePercent is required");
        this.monthlyInstallment = Objects.requireNonNull(monthlyInstallment, "monthlyInstallment is required");
        this.totalInterest = Objects.requireNonNull(totalInterest, "totalInterest is required");
        this.totalRepayment = Objects.requireNonNull(totalRepayment, "totalRepayment is required");
        this.existingMonthlyDebt = Objects.requireNonNull(existingMonthlyDebt, "existingMonthlyDebt is required");
        this.monthlyIncomeSnapshot = Objects.requireNonNull(monthlyIncomeSnapshot, "monthlyIncomeSnapshot is required");
        this.debtRatioPercent = Objects.requireNonNull(debtRatioPercent, "debtRatioPercent is required");
        this.status = Objects.requireNonNull(initialStatus, "initialStatus is required");
        this.requester = requiredText(requester, "requester", 80);
        this.purpose = purpose == null || purpose.isBlank() ? null : requiredText(purpose, "purpose", 160);
        this.rejectionReason = rejectionReason == null ? null : truncate(rejectionReason, 200);
        this.overrideApplied = false;
        this.analystAlerted = false;
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public BigDecimal getPrincipalAmount() {
        return principalAmount;
    }

    public MonetaryCurrency getCurrency() {
        return currency;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public BigDecimal getAnnualRatePercent() {
        return annualRatePercent;
    }

    public BigDecimal getMonthlyInstallment() {
        return monthlyInstallment;
    }

    public BigDecimal getTotalInterest() {
        return totalInterest;
    }

    public BigDecimal getTotalRepayment() {
        return totalRepayment;
    }

    public BigDecimal getExistingMonthlyDebt() {
        return existingMonthlyDebt;
    }

    public BigDecimal getMonthlyIncomeSnapshot() {
        return monthlyIncomeSnapshot;
    }

    public BigDecimal getDebtRatioPercent() {
        return debtRatioPercent;
    }

    public CreditApplicationStatus getStatus() {
        return status;
    }

    public String getRequester() {
        return requester;
    }

    public String getPurpose() {
        return purpose;
    }

    public boolean isOverrideApplied() {
        return overrideApplied;
    }

    public String getOverrideBy() {
        return overrideBy;
    }

    public String getOverrideJustification() {
        return overrideJustification;
    }

    public boolean isAnalystAlerted() {
        return analystAlerted;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }

    public void markAdvisorApproved() {
        requireStatus(CreditApplicationStatus.SUBMITTED);
        this.status = CreditApplicationStatus.ADVISOR_APPROVED;
    }

    public void markDirectorApproved() {
        requireStatus(CreditApplicationStatus.ADVISOR_APPROVED);
        this.status = CreditApplicationStatus.DIRECTOR_APPROVED;
    }

    public void applyDirectorOverride(String director, String justification) {
        requireStatus(CreditApplicationStatus.BLOCKED_DEBT_RATIO);
        if (debtRatioPercent.compareTo(DIRECTOR_OVERRIDE_LIMIT_PERCENT) > 0) {
            throw new InvalidCreditStateException(
                    "Debt ratio exceeds 45% hard limit and cannot be overridden"
            );
        }
        this.overrideApplied = true;
        this.overrideBy = requiredText(director, "director", 80);
        this.overrideJustification = requiredText(justification, "justification", 300);
        this.analystAlerted = true;
        this.status = CreditApplicationStatus.DIRECTOR_APPROVED;
    }

    public void markAnalystApproved() {
        requireStatus(CreditApplicationStatus.DIRECTOR_APPROVED);
        this.status = CreditApplicationStatus.APPROVED;
    }

    public void markRejected(String reason) {
        if (status == CreditApplicationStatus.APPROVED || status == CreditApplicationStatus.REJECTED) {
            throw new InvalidCreditStateException("Credit application cannot be rejected from status " + status);
        }
        this.status = CreditApplicationStatus.REJECTED;
        this.rejectionReason = truncate(reason == null || reason.isBlank() ? "Rejected" : reason, 200);
    }

    public void requireStatus(CreditApplicationStatus expected) {
        if (status != expected) {
            throw new InvalidCreditStateException(
                    "Expected credit application status " + expected + " but found " + status
            );
        }
    }

    @PrePersist
    private void beforeInsert() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void beforeUpdate() {
        this.updatedAt = Instant.now();
    }

    private static String requiredText(String value, String fieldName, int maxLength) {
        Objects.requireNonNull(value, fieldName + " is required");
        String normalized = value.trim();
        if (normalized.isEmpty() || normalized.length() > maxLength) {
            throw new InvalidCreditRequestException(
                    fieldName + " must be non-blank and at most " + maxLength + " characters"
            );
        }
        return normalized;
    }

    private static String truncate(String value, int maxLength) {
        String trimmed = value.trim();
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }
}
