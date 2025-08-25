package com.creditsimulator.service;

import com.creditsimulator.model.*;

public class VehicleFactoryService {
    public Vehicle create(String input) {
        if (input == null) throw new IllegalArgumentException("Jenis kendaraan required");
        String s = input.trim().toLowerCase();
        switch (s) {
            case "mobil":
            case "car":
                return new Car();
            case "motor":
            case "motorcycle":
                return new Motorcycle();
            default:
                throw new IllegalArgumentException("Unknown vehicle type: " + input);
        }
    }
}
