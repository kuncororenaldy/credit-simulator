package com.creditsimulator.model;

import java.math.BigDecimal;

public class Loan {
    private final Vehicle vehicle;
    private final boolean newCondition;
    private final int year;
    private final BigDecimal amount;
    private final int tenorYears;
    private final BigDecimal downPayment;


    public Loan(Vehicle vehicle, boolean newCondition, int year, BigDecimal amount, int tenorYears, BigDecimal downPayment) {
        this.vehicle = vehicle;
        this.newCondition = newCondition;
        this.year = year;
        this.amount = amount;
        this.tenorYears = tenorYears;
        this.downPayment = downPayment;
    }

    public Vehicle getVehicle() { return vehicle; }
    public boolean isNewCondition() { return newCondition; }
    public int getYear() { return year; }
    public BigDecimal getAmount() { return amount; }
    public int getTenorYears() { return tenorYears; }
    public BigDecimal getDownPayment() { return downPayment; }
}
