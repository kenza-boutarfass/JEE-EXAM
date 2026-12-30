package ma.ensam.bankcore.core.application.credit;

import ma.ensam.bankcore.core.application.exception.InvalidCreditRequestException;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.dto.credit.AmortizationLineDto;
import ma.ensam.bankcore.core.dto.credit.CreditSimulationResponseDto;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Calculateur financier de crédit (F-11, F-14, RM-02) en {@link BigDecimal}
 * avec arrondi explicite {@link RoundingMode#HALF_UP}.
 */
public final class CreditCalculator {
    public static final MathContext PRECISION = MathContext.DECIMAL128;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWELVE_HUNDRED = new BigDecimal("1200");

    private CreditCalculator() {
    }

    public static CreditSimulationResponseDto simulate(
            BigDecimal principalAmount,
            MonetaryCurrency currency,
            int durationMonths,
            BigDecimal annualRatePercent
    ) {
        Objects.requireNonNull(principalAmount, "principalAmount is required");
        Objects.requireNonNull(currency, "currency is required");
        Objects.requireNonNull(annualRatePercent, "annualRatePercent is required");
        if (principalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidCreditRequestException("Principal amount must be positive");
        }
        if (durationMonths < 1 || durationMonths > 360) {
            throw new InvalidCreditRequestException("Duration must be between 1 and 360 months");
        }
        if (annualRatePercent.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidCreditRequestException("Annual rate cannot be negative");
        }

        BigDecimal principal = principalAmount.setScale(2, ROUNDING);
        BigDecimal rate = annualRatePercent.setScale(4, ROUNDING);
        BigDecimal monthlyRate = rate.divide(TWELVE_HUNDRED, PRECISION);
        BigDecimal monthlyInstallment = computeMonthlyInstallment(principal, durationMonths, monthlyRate);

        List<AmortizationLineDto> schedule = buildAmortizationSchedule(
                principal,
                durationMonths,
                monthlyRate,
                monthlyInstallment
        );
        BigDecimal totalRepayment = schedule.stream()
                .map(AmortizationLineDto::installmentAmount)
                .reduce(BigDecimal.ZERO.setScale(2, ROUNDING), BigDecimal::add);
        BigDecimal totalInterest = totalRepayment.subtract(principal).setScale(2, ROUNDING);

        return new CreditSimulationResponseDto(
                principal,
                currency,
                durationMonths,
                rate,
                monthlyInstallment,
                totalInterest,
                totalRepayment,
                schedule
        );
    }

    /**
     * Calcule le taux d'endettement en pourcentage :
     * ((existingMonthlyDebt + newMonthlyInstallment) / monthlyIncome) * 100, arrondi HALF_UP à 4 décimales.
     */
    public static BigDecimal computeDebtRatioPercent(
            BigDecimal existingMonthlyDebt,
            BigDecimal newMonthlyInstallment,
            BigDecimal monthlyIncome
    ) {
        Objects.requireNonNull(existingMonthlyDebt, "existingMonthlyDebt is required");
        Objects.requireNonNull(newMonthlyInstallment, "newMonthlyInstallment is required");
        Objects.requireNonNull(monthlyIncome, "monthlyIncome is required");
        if (monthlyIncome.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidCreditRequestException("Client monthly income must be positive");
        }
        if (existingMonthlyDebt.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidCreditRequestException("Existing monthly debt cannot be negative");
        }
        BigDecimal totalMonthlyCharges = existingMonthlyDebt.add(newMonthlyInstallment);
        return totalMonthlyCharges
                .multiply(HUNDRED, PRECISION)
                .divide(monthlyIncome, 4, ROUNDING);
    }

    private static BigDecimal computeMonthlyInstallment(
            BigDecimal principal,
            int durationMonths,
            BigDecimal monthlyRate
    ) {
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(durationMonths), 2, ROUNDING);
        }
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate, PRECISION);
        BigDecimal factor = onePlusR.pow(durationMonths, PRECISION);
        BigDecimal numerator = principal.multiply(monthlyRate, PRECISION).multiply(factor, PRECISION);
        BigDecimal denominator = factor.subtract(BigDecimal.ONE, PRECISION);
        return numerator.divide(denominator, 2, ROUNDING);
    }

    private static List<AmortizationLineDto> buildAmortizationSchedule(
            BigDecimal principal,
            int durationMonths,
            BigDecimal monthlyRate,
            BigDecimal monthlyInstallment
    ) {
        List<AmortizationLineDto> lines = new ArrayList<>(durationMonths);
        BigDecimal remaining = principal;

        for (int month = 1; month <= durationMonths; month++) {
            BigDecimal opening = remaining;
            BigDecimal interest = opening.multiply(monthlyRate, PRECISION).setScale(2, ROUNDING);
            BigDecimal principalPart;
            BigDecimal installment;

            if (month == durationMonths) {
                principalPart = opening;
                installment = principalPart.add(interest).setScale(2, ROUNDING);
                remaining = BigDecimal.ZERO.setScale(2, ROUNDING);
            } else {
                principalPart = monthlyInstallment.subtract(interest).setScale(2, ROUNDING);
                if (principalPart.compareTo(opening) > 0) {
                    principalPart = opening;
                }
                installment = principalPart.add(interest).setScale(2, ROUNDING);
                remaining = opening.subtract(principalPart).setScale(2, ROUNDING);
            }

            lines.add(new AmortizationLineDto(
                    month,
                    opening,
                    interest,
                    principalPart,
                    installment,
                    remaining
            ));
        }
        return List.copyOf(lines);
    }
}
