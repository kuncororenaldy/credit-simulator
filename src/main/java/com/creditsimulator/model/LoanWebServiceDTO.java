package com.creditsimulator.model;

public class LoanWebServiceDTO {
    private String vehicleType;
    private String condition;
    private int year;
    private long loanAmount;
    private int tenorYears;
    private long downPayment;

    public LoanWebServiceDTO() {}

    public LoanWebServiceDTO(String vehicleType, String condition, int year, long loanAmount, int tenorYears, long downPayment) {
        this.vehicleType = vehicleType;
        this.condition = condition;
        this.year = year;
        this.loanAmount = loanAmount;
        this.tenorYears = tenorYears;
        this.downPayment = downPayment;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public long getLoanAmount() {
        return loanAmount;
    }

    public void setLoanAmount(long loanAmount) {
        this.loanAmount = loanAmount;
    }

    public int getTenorYears() {
        return tenorYears;
    }

    public void setTenorYears(int tenorYears) {
        this.tenorYears = tenorYears;
    }

    public long getDownPayment() {
        return downPayment;
    }

    public void setDownPayment(long downPayment) {
        this.downPayment = downPayment;
    }
}
