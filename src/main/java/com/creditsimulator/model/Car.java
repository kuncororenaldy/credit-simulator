package com.creditsimulator.model;

public class Car implements Vehicle {
    @Override public String name() { return "Mobil"; }
    @Override public double baseRatePercent() { return 8.0; }
}
