package com.carmanagement.cli.command;

import com.carmanagement.cli.client.BackendClient;
import com.carmanagement.cli.model.Car;
import com.carmanagement.cli.util.ArgumentParser;

public class CreateCarCommand {
    private final BackendClient client;
    
    public CreateCarCommand(BackendClient client) {
        this.client = client;
    }
    
    public void execute(ArgumentParser parser) {
        try {
            String brand = parser.getString("brand");
            String model = parser.getString("model");
            int year = parser.getInt("year");
            
            if (brand == null || model == null) {
                System.err.println("Error: --brand and --model are required");
                return;
            }
            
            Car car = client.createCar(brand, model, year);
            
            System.out.println("✓ Car created successfully!");
            System.out.println("  ID: " + car.getId());
            System.out.println("  Brand: " + car.getBrand());
            System.out.println("  Model: " + car.getModel());
            System.out.println("  Year: " + car.getYear());
            
        } catch (Exception e) {
            System.err.println("Error creating car: " + e.getMessage());
        }
    }
}

