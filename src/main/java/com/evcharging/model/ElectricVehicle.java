package com.evcharging.model;

public class ElectricVehicle extends Vehicle {
    private final double batteryCapacityKwh;
    private double currentChargeKwh;
    private final int priorityWeight;

    public ElectricVehicle(String vehicleId, String ownerName, double batteryCapacityKwh, double currentChargeKwh, int priorityWeight) {
        super(vehicleId, ownerName);
        if (batteryCapacityKwh <= 0) throw new IllegalArgumentException("Battery capacity must be positive");
        if (currentChargeKwh < 0 || currentChargeKwh > batteryCapacityKwh) throw new IllegalArgumentException("Current charge out of range");
        if (priorityWeight < 1) throw new IllegalArgumentException("Priority weight must be >= 1");
        this.batteryCapacityKwh = batteryCapacityKwh;
        this.currentChargeKwh = currentChargeKwh;
        this.priorityWeight = priorityWeight;
    }

    public double getBatteryCapacityKwh() { return batteryCapacityKwh; }
    public double getCurrentChargeKwh() { return currentChargeKwh; }
    public double getChargePercentage() { return (currentChargeKwh / batteryCapacityKwh) * 100.0; }
    public double getMissingKwh() { return batteryCapacityKwh - currentChargeKwh; }

    public double charge(double amountKwh) {
        if (amountKwh <= 0) return 0;
        double added = Math.min(amountKwh, getMissingKwh());
        currentChargeKwh += added;
        return added;
    }

    public boolean isFull() { return getMissingKwh() <= 0.0001; }
    @Override public int getPriorityWeight() { return priorityWeight; }
    @Override public String getVehicleType() { return "EV"; }

    @Override
    public String toString() {
        return String.format("EV[%s, owner=%s, %.1f/%.1f kWh (%.0f%%), priority=%d]",
                getVehicleId(), getOwnerName(), currentChargeKwh, batteryCapacityKwh, getChargePercentage(), priorityWeight);
    }
}