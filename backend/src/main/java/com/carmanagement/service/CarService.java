package com.carmanagement.service;

import com.carmanagement.exception.CarNotFoundException;
import com.carmanagement.model.Car;
import com.carmanagement.model.FuelEntry;
import com.carmanagement.model.FuelStats;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CarService {
    private final Map<Long, Car> cars = new ConcurrentHashMap<>();
    private final AtomicLong carIdGenerator = new AtomicLong(1);
    private final AtomicLong fuelEntryIdGenerator = new AtomicLong(1);
    
    public Car createCar(String brand, String model, int year) {
        Long id = carIdGenerator.getAndIncrement();
        Car car = new Car(id, brand, model, year);
        car.setCreatedAt(LocalDateTime.now());
        cars.put(id, car);
        return car;
    }
    
    public List<Car> getAllCars() {
        List<Car> carList = new ArrayList<>(cars.values());
        carList.sort(Comparator.comparing(Car::getId));
        return carList;
    }
    
    public Car getCarById(Long id) {
        Car car = cars.get(id);
        if (car == null) {
            throw new CarNotFoundException(id);
        }
        return car;
    }
    
    public FuelEntry addFuelEntry(Long carId, double liters, double price, int odometer) {
        Car car = getCarById(carId);
        
        // Validate odometer is >= previous highest odometer (if entries exist)
        if (!car.getFuelEntries().isEmpty()) {
            int maxOdometer = car.getFuelEntries().stream()
                    .mapToInt(FuelEntry::getOdometer)
                    .max()
                    .orElse(0);
            
            if (odometer < maxOdometer) {
                throw new IllegalArgumentException(
                    "Odometer reading (" + odometer + ") must be greater than or equal to " +
                    "the previous highest reading (" + maxOdometer + ")");
            }
        }
        
        Long entryId = fuelEntryIdGenerator.getAndIncrement();
        FuelEntry entry = new FuelEntry(entryId, liters, price, odometer);
        entry.setTimestamp(LocalDateTime.now());
        
        car.getFuelEntries().add(entry);
        return entry;
    }
    
    public FuelStats getFuelStats(Long carId) {
        Car car = getCarById(carId);
        List<FuelEntry> entries = car.getFuelEntries();
        
        // Calculate total fuel (sum all liters)
        double totalFuel = entries.stream()
                .mapToDouble(FuelEntry::getLiters)
                .sum();
        
        // Calculate total cost (sum all prices)
        double totalCost = entries.stream()
                .mapToDouble(FuelEntry::getPrice)
                .sum();
        
        // Calculate average consumption
        double avgConsumption = 0.0;
        
        // If less than 2 entries, return 0.0 for avgConsumption
        if (entries.size() >= 2) {
            // Sort entries by odometer
            List<FuelEntry> sortedEntries = new ArrayList<>(entries);
            sortedEntries.sort(Comparator.comparingInt(FuelEntry::getOdometer));
            
            int lowestOdometer = sortedEntries.get(0).getOdometer();
            int highestOdometer = sortedEntries.get(sortedEntries.size() - 1).getOdometer();
            int distance = highestOdometer - lowestOdometer;
            
            // If distance = 0, return 0.0
            if (distance > 0) {
                // avgConsumption = (totalFuel / distance) * 100
                avgConsumption = (totalFuel / distance) * 100;
            }
        }
        
        return new FuelStats(totalFuel, totalCost, avgConsumption);
    }
}

