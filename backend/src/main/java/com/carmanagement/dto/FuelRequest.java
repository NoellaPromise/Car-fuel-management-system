package com.carmanagement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class FuelRequest {
    @NotNull(message = "Liters is required")
    @Min(value = 0, message = "Liters must be greater than 0")
    private Double liters;
    
    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price must be greater than 0")
    private Double price;
    
    @NotNull(message = "Odometer is required")
    @Min(value = 0, message = "Odometer must be greater than or equal to 0")
    private Integer odometer;
    
    public FuelRequest() {
    }
    
    public FuelRequest(Double liters, Double price, Integer odometer) {
        this.liters = liters;
        this.price = price;
        this.odometer = odometer;
    }
    
    public Double getLiters() {
        return liters;
    }
    
    public void setLiters(Double liters) {
        this.liters = liters;
    }
    
    public Double getPrice() {
        return price;
    }
    
    public void setPrice(Double price) {
        this.price = price;
    }
    
    public Integer getOdometer() {
        return odometer;
    }
    
    public void setOdometer(Integer odometer) {
        this.odometer = odometer;
    }
}

