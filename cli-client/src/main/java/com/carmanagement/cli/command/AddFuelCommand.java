package com.carmanagement.cli.command;

import com.carmanagement.cli.client.BackendClient;
import com.carmanagement.cli.model.FuelEntry;
import com.carmanagement.cli.util.ArgumentParser;

public class AddFuelCommand {
    private final BackendClient client;
    
    public AddFuelCommand(BackendClient client) {
        this.client = client;
    }
    
    public void execute(ArgumentParser parser) {
        try {
            long carId = parser.getLong("carId");
            double liters = parser.getDouble("liters");
            double price = parser.getDouble("price");
            int odometer = parser.getInt("odometer");
            
            FuelEntry entry = client.addFuelEntry(carId, liters, price, odometer);
            
            System.out.println("✓ Fuel entry added successfully!");
            System.out.println("  Entry ID: " + entry.getId());
            System.out.println("  Liters: " + entry.getLiters());
            System.out.println("  Price: $" + String.format("%.2f", entry.getPrice()));
            System.out.println("  Odometer: " + entry.getOdometer() + " km");
            
        } catch (Exception e) {
            System.err.println("Error adding fuel entry: " + e.getMessage());
        }
    }
}

