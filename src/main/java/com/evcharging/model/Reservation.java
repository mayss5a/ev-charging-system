package com.evcharging.model;

import com.evcharging.enums.PortStatus;
import com.evcharging.enums.ReservationStatus;

public class Reservation {
    private final String reservationId;
    private final ElectricVehicle vehicle;
    private final ChargingStation station;
    private final double requestedKwh;
    private final double requestedHours;
    private ReservationStatus status;
    private ChargingPort assignedPort;
    private final long createdAt;

    public Reservation(String reservationId, ElectricVehicle vehicle, ChargingStation station, double requestedKwh, double requestedHours) {
        if (reservationId == null || reservationId.isBlank()) throw new IllegalArgumentException("Reservation ID cannot be empty");
        if (requestedKwh <= 0 || requestedHours <= 0) throw new IllegalArgumentException("Requested kWh and hours must be positive");
        this.reservationId = reservationId;
        this.vehicle = vehicle;
        this.station = station;
        this.requestedKwh = requestedKwh;
        this.requestedHours = requestedHours;
        this.status = ReservationStatus.PENDING;
        this.createdAt = System.currentTimeMillis();
    }

    public String getReservationId() { return reservationId; }
    public ElectricVehicle getVehicle() { return vehicle; }
    public ChargingStation getStation() { return station; }
    public double getRequestedKwh() { return requestedKwh; }
    public double getRequestedHours() { return requestedHours; }
    public ReservationStatus getStatus() { return status; }
    public ChargingPort getAssignedPort() { return assignedPort; }
    public long getCreatedAt() { return createdAt; }

    public void setStatus(ReservationStatus status) { this.status = status; }

    public void assignPort(ChargingPort port) {
        if (port == null) throw new IllegalArgumentException("Port cannot be null");
        this.assignedPort = port;
        port.setStatus(PortStatus.RESERVED);
        this.status = ReservationStatus.ACTIVE;
    }

    public void cancel() {
        if (status == ReservationStatus.COMPLETED) throw new IllegalStateException("Cannot cancel a completed reservation");
        if (assignedPort != null) assignedPort.setStatus(PortStatus.AVAILABLE);
        this.status = ReservationStatus.CANCELLED;
    }
    @Override
    public String toString() {
        return String.format("Reservation[%s, vehicle=%s, station=%s, %.1f kWh, status=%s]",
                reservationId, vehicle.getVehicleId(), station.getName(), requestedKwh, status);
    }
}