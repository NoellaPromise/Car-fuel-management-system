package com.carmanagement.cli.client;

import com.carmanagement.cli.model.Car;
import com.carmanagement.cli.model.FuelEntry;
import com.carmanagement.cli.model.FuelStats;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class BackendClient {
    private final HttpClient httpClient;
    private final String baseUrl;
    private final ObjectMapper objectMapper;
    
    public BackendClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build();
        this.objectMapper = new ObjectMapper();
        // Register JavaTimeModule to handle LocalDateTime and other Java 8 date/time types
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    public Car createCar(String brand, String model, int year) throws IOException, InterruptedException {
        // Create JSON request body using ObjectMapper for proper escaping
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("brand", brand);
        requestBody.put("model", model);
        requestBody.put("year", year);
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        
        // Build POST request to /api/cars
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/cars"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();
        
        // Send request
        HttpResponse<String> response = httpClient.send(
            request, 
            HttpResponse.BodyHandlers.ofString()
        );
        
        // Check status code
        if (response.statusCode() == 201) {
            // Parse JSON response to Car object
            return objectMapper.readValue(response.body(), Car.class);
        } else {
            throw new RuntimeException("Failed to create car: " + response.body());
        }
    }
    
    public FuelEntry addFuelEntry(long carId, double liters, double price, int odometer) 
            throws IOException, InterruptedException {
        // Create JSON request body using ObjectMapper for proper escaping
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("liters", liters);
        requestBody.put("price", price);
        requestBody.put("odometer", odometer);
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        
        // Build POST request to /api/cars/{id}/fuel
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/cars/" + carId + "/fuel"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();
        
        // Send request
        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );
        
        if (response.statusCode() == 201) {
            return objectMapper.readValue(response.body(), FuelEntry.class);
        } else if (response.statusCode() == 404) {
            throw new RuntimeException("Car not found with ID: " + carId);
        } else {
            throw new RuntimeException("Failed to add fuel entry: " + response.body());
        }
    }
    
    public FuelStats getFuelStats(long carId) throws IOException, InterruptedException {
      // Build GET request to /servlet/fuel-stats?carId={id}
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/servlet/fuel-stats?carId=" + carId))
            .GET()
            .build();
        
        // Send and parse response to FuelStats
        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );
        
        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), FuelStats.class);
        } else if (response.statusCode() == 404) {
            throw new RuntimeException("Car not found with ID: " + carId);
        } else {
            throw new RuntimeException("Failed to get stats: " + response.body());
        }
    }
}

