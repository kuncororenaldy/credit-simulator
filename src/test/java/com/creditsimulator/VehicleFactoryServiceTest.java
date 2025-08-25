package com.creditsimulator;

import com.creditsimulator.model.*;
import com.creditsimulator.service.VehicleFactoryService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VehicleFactoryServiceTest {

    @Test
    void createsCar() {
        assertTrue(new VehicleFactoryService().create("Mobil") instanceof Car);
    }

    @Test
    void createsMotor() {
        assertTrue(new VehicleFactoryService().create("Motor") instanceof Motorcycle);
    }
}
