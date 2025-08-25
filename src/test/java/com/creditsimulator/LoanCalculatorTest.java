package com.creditsimulator;

import com.creditsimulator.model.*;
import com.creditsimulator.service.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class LoanCalculatorTest {

    @Test
    void interestProgression() {
        InterestRateStrategyService s = new InterestRateStrategyService();
        Vehicle car = new Car();
        assertEquals(8.0, s.annualRatePercentForYear(car, 1), 1e-9);
        assertEquals(8.1, s.annualRatePercentForYear(car, 2), 1e-9);
        assertEquals(8.7, s.annualRatePercentForYear(car, 3), 1e-9);
        assertEquals(8.8, s.annualRatePercentForYear(car, 4), 1e-9);
    }


    @Test
    void monthlyPaymentComputes() {
        Loan loan = new Loan(new Car(), true, 2025, new BigDecimal("200000000"), 5, new BigDecimal("80000000"));
        LoanCalculatorService calc = new LoanCalculatorService(new InterestRateStrategyService());
        CalculationResult calculationResult = calc.calculate(loan);
        assertEquals(5, calculationResult.getMonthlyByYear().size());
        assertTrue(calculationResult.getMonthlyByYear().get(1).doubleValue() > 0);
    }
}
