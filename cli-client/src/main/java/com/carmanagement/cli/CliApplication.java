package com.carmanagement.cli;

import com.carmanagement.cli.client.BackendClient;
import com.carmanagement.cli.command.AddFuelCommand;
import com.carmanagement.cli.command.CreateCarCommand;
import com.carmanagement.cli.command.FuelStatsCommand;
import com.carmanagement.cli.util.ArgumentParser;

import java.util.Arrays;

public class CliApplication {
    
    private static final String BASE_URL = "http://localhost:8080";
    
    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }
        
        String command = args[0];
        String[] commandArgs = Arrays.copyOfRange(args, 1, args.length);
        
        BackendClient client = new BackendClient(BASE_URL);
        ArgumentParser parser = new ArgumentParser(commandArgs);
        
        try {
            switch (command) {
                case "create-car":
                    new CreateCarCommand(client).execute(parser);
                    break;
                    
                case "add-fuel":
                    new AddFuelCommand(client).execute(parser);
                    break;
                    
                case "fuel-stats":
                    new FuelStatsCommand(client).execute(parser);
                    break;
                    
                default:
                    System.err.println("Unknown command: " + command);
                    printUsage();
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private static void printUsage() {
        System.out.println("Car Management CLI");
        System.out.println("\nUsage:");
        System.out.println("  create-car --brand <brand> --model <model> --year <year>");
        System.out.println("  add-fuel --carId <id> --liters <liters> --price <price> --odometer <km>");
        System.out.println("  fuel-stats --carId <id>");
        System.out.println("\nExamples:");
        System.out.println("  create-car --brand Toyota --model Corolla --year 2018");
        System.out.println("  add-fuel --carId 1 --liters 40 --price 52.5 --odometer 45000");
        System.out.println("  fuel-stats --carId 1");
    }
}

