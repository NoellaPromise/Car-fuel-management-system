package com.carmanagement.controller;

import com.carmanagement.dto.CarRequest;
import com.carmanagement.dto.FuelRequest;
import com.carmanagement.model.Car;
import com.carmanagement.model.FuelEntry;
import com.carmanagement.model.FuelStats;
import com.carmanagement.service.CarService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {
    
    private final CarService carService;
    
    public CarController(CarService carService) {
        this.carService = carService;
    }
    
    @PostMapping
    public ResponseEntity<Car> createCar(@Valid @RequestBody CarRequest request) {
        // Validate request fields (handled by @Valid annotation)
        if (request.getBrand() == null || request.getBrand().trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be null or empty");
        }
        if (request.getModel() == null || request.getModel().trim().isEmpty()) {
            throw new IllegalArgumentException("Model cannot be null or empty");
        }
        if (request.getYear() == null || request.getYear() < 1900) {
            throw new IllegalArgumentException("Year must be greater than 1900");
        }
        
        Car car = carService.createCar(
            request.getBrand().trim(),
            request.getModel().trim(),
            request.getYear()
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(car);
    }
    
    @GetMapping
    public ResponseEntity<List<Car>> getAllCars() {
        List<Car> cars = carService.getAllCars();
        return ResponseEntity.ok(cars);
    }
    
    @PostMapping("/{id}/fuel")
    public ResponseEntity<FuelEntry> addFuel(
            @PathVariable("id") Long id,
            @Valid @RequestBody FuelRequest request) {
        
        // Validate request
        if (request.getLiters() == null || request.getLiters() <= 0) {
            throw new IllegalArgumentException("Liters must be greater than 0");
        }
        if (request.getPrice() == null || request.getPrice() <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }
        if (request.getOdometer() == null || request.getOdometer() < 0) {
            throw new IllegalArgumentException("Odometer must be greater than or equal to 0");
        }
        
        FuelEntry entry = carService.addFuelEntry(
            id,
            request.getLiters(),
            request.getPrice(),
            request.getOdometer()
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(entry);
    }
    
    @GetMapping("/{id}/fuel/stats")
    public ResponseEntity<FuelStats> getFuelStats(@PathVariable("id") Long id) {
        FuelStats stats = carService.getFuelStats(id);
        return ResponseEntity.ok(stats);
    }
}

