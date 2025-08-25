package com.creditsimulator.model;

import java.math.BigDecimal;
import java.util.Map;

public class CalculationResult {

    private final Loan loan;
    private final Map<Integer, BigDecimal> monthlyByYear;
    private final Map<Integer, BigDecimal> annualRateByYear;

    public CalculationResult(Loan loan, Map<Integer, BigDecimal> monthlyByYear, Map<Integer, BigDecimal> annualRateByYear) {
        this.loan = loan;
        this.monthlyByYear = monthlyByYear;
        this.annualRateByYear = annualRateByYear;
    }

    public Loan getLoan() { return loan; }
    public Map<Integer, BigDecimal> getMonthlyByYear() { return monthlyByYear; }
    public Map<Integer, BigDecimal> getAnnualRateByYear() { return annualRateByYear; }
}
