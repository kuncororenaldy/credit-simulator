package com.creditsimulator.service;

import com.creditsimulator.model.Vehicle;

public class InterestRateStrategyService {
    public double annualRatePercentForYear(Vehicle vehicle, int yearIndex) {
        if (yearIndex < 1) throw new IllegalArgumentException("yearIndex starts at 1");
        double base = vehicle.baseRatePercent();
        int k = yearIndex - 1;
        double plusEachYear = 0.1 * k;
        double plusEveryTwo = 0.5 * (k / 2);
        return base + plusEachYear + plusEveryTwo;
    }
}
