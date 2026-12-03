package com.evcharging.model;

import com.evcharging.enums.PortStatus;
import com.evcharging.enums.ReservationStatus;
import com.evcharging.report.UtilizationReport;
import com.evcharging.strategy.ChargingStrategy;
import java.util.ArrayList;
import java.util.List;

public class ChargingManager {
    private final List<ElectricVehicle> vehicles;
    private final List<ChargingStation> stations;
    private final List<Reservation> reservations;
    private final List<ChargingSession> completedSessions;
    private ChargingStrategy strategy;
    private int reservationCounter;

    public ChargingManager(ChargingStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Strategy required");
        this.strategy = strategy;
        this.vehicles = new ArrayList<>();
        this.stations = new ArrayList<>();
        this.reservations = new ArrayList<>();
        this.completedSessions = new ArrayList<>();
        this.reservationCounter = 0;
    }

    public void registerVehicle(ElectricVehicle vehicle) {
        if (vehicle == null) throw new IllegalArgumentException("Vehicle required");
        if (vehicles.stream().anyMatch(v -> v.getVehicleId().equals(vehicle.getVehicleId()))) {
            throw new IllegalArgumentException("Duplicate vehicle ID: " + vehicle.getVehicleId());
        }
        vehicles.add(vehicle);
    }

    public void addStation(ChargingStation station) {
        if (station == null) throw new IllegalArgumentException("Station required");
        stations.add(station);
    }

    public void setStrategy(ChargingStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Strategy required");
        this.strategy = strategy;
    }

    public ChargingStrategy getStrategy() { return strategy; }

    public Reservation createReservation(ElectricVehicle vehicle, ChargingStation station, double requestedKwh, double hours) {
        if (!vehicles.contains(vehicle)) throw new IllegalArgumentException("Vehicle not registered");
        if (!stations.contains(station)) throw new IllegalArgumentException("Station not registered");
        reservationCounter++;
        Reservation r = new Reservation("RES-" + reservationCounter, vehicle, station, requestedKwh, hours);
        reservations.add(r);
        return r;
    }

    public List<Reservation> getPendingForStation(ChargingStation station) {
        List<Reservation> pending = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getStation().equals(station) && r.getStatus() == ReservationStatus.PENDING) pending.add(r);
        }
        return pending;
    }

    public List<Reservation> allocatePorts(ChargingStation station) {
        List<Reservation> allocated = new ArrayList<>();
        List<Reservation> pending = getPendingForStation(station);
        int available = station.getAvailablePortCount();
        while (available > 0 && !pending.isEmpty()) {
            Reservation chosen = strategy.selectNext(pending);
            if (chosen == null) break;
            ChargingPort port = station.getAvailablePorts().get(0);
            chosen.assignPort(port);
            pending.remove(chosen);
            available--;
            allocated.add(chosen);
        }
        return allocated;
    }

    public void cancelReservation(Reservation r) {
        if (r == null) throw new IllegalArgumentException("Reservation required");
        r.cancel();
    }

    public ChargingSession runSession(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.ACTIVE) throw new IllegalStateException("Reservation must be ACTIVE with an assigned port");
        ChargingPort port = reservation.getAssignedPort();
        if (port == null) throw new IllegalStateException("No port assigned");
        port.setStatus(PortStatus.OCCUPIED);
        ChargingSession session = new ChargingSession(reservation, port, reservation.getRequestedKwh(), reservation.getRequestedHours());
        session.simulateCharging();
        completedSessions.add(session);
        return session;
    }

    public UtilizationReport buildReport() { return new UtilizationReport(stations, completedSessions, strategy.getStrategyName()); }
    public List<ChargingSession> getCompletedSessions() { return completedSessions; }
    public List<Reservation> getAllReservations() { return reservations; }
    public List<ElectricVehicle> getVehicles() { return vehicles; }
    public List<ChargingStation> getStations() { return stations; }
}