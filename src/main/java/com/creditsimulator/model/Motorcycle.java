package com.creditsimulator.model;

public class Motorcycle implements Vehicle {
    @Override public String name() { return "Motor"; }
    @Override public double baseRatePercent() { return 9.0; }
}
