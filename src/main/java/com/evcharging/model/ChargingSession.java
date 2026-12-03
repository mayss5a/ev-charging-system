package com.evcharging.model;

import com.evcharging.enums.ReservationStatus;

public class ChargingSession {
    private final Reservation reservation;
    private final ChargingPort port;
    private final double requestedKwh;
    private final double plannedHours;
    private double deliveredKwh;
    private boolean completed;

    public ChargingSession(Reservation reservation, ChargingPort port, double requestedKwh, double plannedHours) {
        this.reservation = reservation;
        this.port = port;
        this.requestedKwh = requestedKwh;
        this.plannedHours = plannedHours;
        this.deliveredKwh = 0;
        this.completed = false;
    }

    public Reservation getReservation() { return reservation; }
    public ChargingPort getPort() { return port; }
    public double getRequestedKwh() { return requestedKwh; }
    public double getPlannedHours() { return plannedHours; }
    public double getDeliveredKwh() { return deliveredKwh; }
    public boolean isCompleted() { return completed; }

    public void simulateCharging() {
        if (completed) throw new IllegalStateException("Session already completed");
        double maxEnergy = port.getMaxPowerKw() * plannedHours;
        double toDeliver = Math.min(maxEnergy, requestedKwh);
        double actuallyAdded = reservation.getVehicle().charge(toDeliver);
        this.deliveredKwh = actuallyAdded;
        completed = true;
        reservation.setStatus(ReservationStatus.COMPLETED);
        port.endSession();
    }

    public void complete() { completed = true; }
       
    @Override
    public String toString() {
        return String.format("Session[%s on %s: %.2f/%.2f kWh, completed=%s]",
                reservation.getReservationId(), port.getPortId(),
                deliveredKwh, requestedKwh, completed);
    }
}