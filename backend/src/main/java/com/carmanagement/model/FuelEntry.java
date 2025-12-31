package com.carmanagement.model;

import java.time.LocalDateTime;

public class FuelEntry {
    private Long id;
    private double liters;
    private double price;
    private int odometer;
    private LocalDateTime timestamp;
    
    public FuelEntry() {
    }
    
    public FuelEntry(Long id, double liters, double price, int odometer) {
        this.id = id;
        this.liters = liters;
        this.price = price;
        this.odometer = odometer;
        this.timestamp = LocalDateTime.now();
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public double getLiters() {
        return liters;
    }
    
    public void setLiters(double liters) {
        this.liters = liters;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public int getOdometer() {
        return odometer;
    }
    
    public void setOdometer(int odometer) {
        this.odometer = odometer;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}

