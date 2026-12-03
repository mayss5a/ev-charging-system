package com.evcharging;

import com.evcharging.enums.ReservationStatus;
import com.evcharging.model.*;
import com.evcharging.strategy.*;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("====== SMART EV CHARGING MANAGEMENT SYSTEM ======\n");

        ChargingStation station = new ChargingStation("S1", "Downtown Charging Hub");
        station.addPort(new ChargingPort("P1", 50));
        station.addPort(new ChargingPort("P2", 22));

        ElectricVehicle standardCar = new ElectricVehicle("EV-001", "Alice", 60, 20, 1);
        ElectricVehicle emergencyVan = new ElectricVehicle("EV-002", "Bob (Emergency Fleet)", 80, 30, 10);
        ElectricVehicle thirdCar = new ElectricVehicle("EV-003", "Carol", 50, 10, 1);

        System.out.println("--- SCENARIO 1a: Port Contention (First-Come-First-Served) ---");
        ChargingManager manager = new ChargingManager(new FirstComeFirstServedStrategy());
        manager.addStation(station);
        manager.registerVehicle(standardCar);
        manager.registerVehicle(emergencyVan);
        manager.registerVehicle(thirdCar);

        manager.createReservation(standardCar, station, 40, 1);
        manager.createReservation(emergencyVan, station, 50, 1);
        manager.createReservation(thirdCar, station, 30, 1);

        List<Reservation> allocated = manager.allocatePorts(station);
        System.out.println("Allocated with FCFS:");
        for (Reservation r : allocated) {
            System.out.println("  " + r + " -> port " + r.getAssignedPort().getPortId());
        }
        System.out.println("  Waiting: " + manager.getPendingForStation(station).size() + "\n");

        System.out.println("--- SCENARIO 1b: Port Contention (Priority-Based) ---");
        for (Reservation r : manager.getAllReservations()) {
            if (r.getStatus() == ReservationStatus.ACTIVE) r.cancel();
        }
        manager.setStrategy(new PriorityBasedStrategy());
        allocated = manager.allocatePorts(station);
        System.out.println("Allocated with Priority-Based:");
        for (Reservation r : allocated) {
            System.out.println("  " + r + " -> port " + r.getAssignedPort().getPortId());
        }
        System.out.println("  Waiting: " + manager.getPendingForStation(station).size() + "\n");

        System.out.println("--- SCENARIO 2: Reservation Cancellation ---");
        List<Reservation> stillWaiting = manager.getPendingForStation(station);
        if (!stillWaiting.isEmpty()) {
            Reservation waiting = stillWaiting.get(0);
            System.out.println("Cancelling waiting reservation: " + waiting.getReservationId() + " for " + waiting.getVehicle().getVehicleId());
            manager.cancelReservation(waiting);
            System.out.println("  Status now: " + waiting.getStatus() + "\n");
        } else {
            System.out.println("  No reservations waiting to be cancelled.\n");
        }
        System.out.println("--- SCENARIO 3: Charging Sessions + Utilization Report ---");
        for (Reservation r : manager.getAllReservations()) {
            if (r.getStatus() == ReservationStatus.ACTIVE) {
                System.out.println("Running session for " + r.getReservationId() + " (" + r.getVehicle().getVehicleId() + ")");
                ChargingSession cs = manager.runSession(r);
                System.out.printf("  Delivered %.2f kWh. Vehicle now: %.1f%% charged%n", cs.getDeliveredKwh(), r.getVehicle().getChargePercentage());
            }
        }
        System.out.println("\n" + manager.buildReport().render());
        System.out.println("\n====== DEMONSTRATION COMPLETE ======");
    }
}