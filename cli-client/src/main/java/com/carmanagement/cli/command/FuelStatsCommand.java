package com.carmanagement.cli.command;

import com.carmanagement.cli.client.BackendClient;
import com.carmanagement.cli.model.FuelStats;
import com.carmanagement.cli.util.ArgumentParser;

public class FuelStatsCommand {
    private final BackendClient client;
    
    public FuelStatsCommand(BackendClient client) {
        this.client = client;
    }
    
    public void execute(ArgumentParser parser) {
        try {
            long carId = parser.getLong("carId");
            
            FuelStats stats = client.getFuelStats(carId);
            
            System.out.println("=== Fuel Statistics for Car #" + carId + " ===");
            System.out.println("Total fuel: " + String.format("%.1f", stats.getTotalFuel()) + " L");
            System.out.println("Total cost: $" + String.format("%.2f", stats.getTotalCost()));
            System.out.println("Average consumption: " + 
                String.format("%.1f", stats.getAvgConsumptionPer100km()) + " L/100km");
            
        } catch (Exception e) {
            System.err.println("Error getting fuel stats: " + e.getMessage());
        }
    }
}

