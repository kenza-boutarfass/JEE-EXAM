package ma.ensam.bankcore.centralbank;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;
import java.math.BigDecimal;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CentralBankScoreResult", propOrder = {
        "cin",
        "creditScore",
        "blacklisted",
        "maxAllowedExposure",
        "evaluatedAt",
        "referenceCode"
})
public class CentralBankScoreResult {

    private String cin;
    private int creditScore;
    private boolean blacklisted;
    private BigDecimal maxAllowedExposure;
    private String evaluatedAt;
    private String referenceCode;

    public CentralBankScoreResult() {
    }

    public CentralBankScoreResult(
            String cin,
            int creditScore,
            boolean blacklisted,
            BigDecimal maxAllowedExposure,
            String evaluatedAt,
            String referenceCode
    ) {
        this.cin = cin;
        this.creditScore = creditScore;
        this.blacklisted = blacklisted;
        this.maxAllowedExposure = maxAllowedExposure;
        this.evaluatedAt = evaluatedAt;
        this.referenceCode = referenceCode;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public int getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(int creditScore) {
        this.creditScore = creditScore;
    }

    public boolean isBlacklisted() {
        return blacklisted;
    }

    public void setBlacklisted(boolean blacklisted) {
        this.blacklisted = blacklisted;
    }

    public BigDecimal getMaxAllowedExposure() {
        return maxAllowedExposure;
    }

    public void setMaxAllowedExposure(BigDecimal maxAllowedExposure) {
        this.maxAllowedExposure = maxAllowedExposure;
    }

    public String getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(String evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public void setReferenceCode(String referenceCode) {
        this.referenceCode = referenceCode;
    }
}
