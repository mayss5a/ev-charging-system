package com.evcharging.model;

public abstract class Vehicle {
    private final String vehicleId;
    private final String ownerName;

    public Vehicle(String vehicleId, String ownerName) {
        if (vehicleId == null || vehicleId.isBlank()) throw new IllegalArgumentException("Vehicle ID cannot be empty");
        if (ownerName == null || ownerName.isBlank()) throw new IllegalArgumentException("Owner name cannot be empty");
        this.vehicleId = vehicleId;
        this.ownerName = ownerName;
    }

    public String getVehicleId() { return vehicleId; }
    public String getOwnerName() { return ownerName; }
    public abstract int getPriorityWeight();
    public abstract String getVehicleType();

    @Override
    public String toString() {
        return String.format("%s[%s, owner=%s]", getVehicleType(), vehicleId, ownerName);
    }
}