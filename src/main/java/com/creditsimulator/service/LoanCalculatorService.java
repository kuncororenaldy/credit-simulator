package com.creditsimulator.service;

import com.creditsimulator.model.Loan;
import com.creditsimulator.model.CalculationResult;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

public class LoanCalculatorService {

    private final InterestRateStrategyService interestRateStrategyService;

    public LoanCalculatorService(InterestRateStrategyService interestRateStrategyService) {
        this.interestRateStrategyService = interestRateStrategyService;
    }

    public CalculationResult calculate(Loan loan) {
        Map<Integer, BigDecimal> monthlyByYear = new LinkedHashMap<>();
        Map<Integer, BigDecimal> annualRateByYear = new LinkedHashMap<>();
        for (int y = 1; y <= loan.getTenorYears(); y++) {
            double annualRate = interestRateStrategyService.annualRatePercentForYear(loan.getVehicle(), y);
            BigDecimal monthly = monthlyPayment(loan.getAmount(), annualRate, loan.getTenorYears() * 12);
            monthlyByYear.put(y, monthly);
            annualRateByYear.put(y, new BigDecimal(String.format(java.util.Locale.ROOT, "%.1f", annualRate)));
        }
        return new CalculationResult(loan, monthlyByYear, annualRateByYear);
    }

    private BigDecimal monthlyPayment(BigDecimal principal, double annualRatePercent, int totalMonths) {
        MathContext mc = new MathContext(16, RoundingMode.HALF_UP);
        BigDecimal monthlyRate = BigDecimal.valueOf(annualRatePercent).divide(BigDecimal.valueOf(100), mc).divide(BigDecimal.valueOf(12), mc);
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(totalMonths), 2, RoundingMode.HALF_UP);
        }
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate, mc);
        BigDecimal pow = onePlusR.pow(totalMonths, mc);
        BigDecimal numerator = principal.multiply(monthlyRate, mc).multiply(pow, mc);
        BigDecimal denominator = pow.subtract(BigDecimal.ONE, mc);
        BigDecimal payment = numerator.divide(denominator, mc);
        return payment.setScale(2, RoundingMode.HALF_UP);
    }
}
