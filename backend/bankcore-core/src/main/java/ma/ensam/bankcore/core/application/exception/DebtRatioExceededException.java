package ma.ensam.bankcore.core.application.exception;

import java.math.BigDecimal;

public class DebtRatioExceededException extends RuntimeException {
    private final BigDecimal debtRatioPercent;

    public DebtRatioExceededException(BigDecimal debtRatioPercent, String message) {
        super(message);
        this.debtRatioPercent = debtRatioPercent;
    }

    public BigDecimal getDebtRatioPercent() {
        return debtRatioPercent;
    }
}
