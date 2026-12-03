package com.evcharging;

import com.evcharging.enums.PortStatus;
import com.evcharging.enums.ReservationStatus;
import com.evcharging.model.*;
import com.evcharging.strategy.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ChargingSystemTest {
    private ChargingStation station;
    private ChargingPort port1;
    private ChargingPort port2;
    private ElectricVehicle standardCar;
    private ElectricVehicle priorityVan;
    private ChargingManager manager;

    @BeforeEach
    void setUp() {
        port1 = new ChargingPort("P1", 50);
        port2 = new ChargingPort("P2", 22);
        station = new ChargingStation("S1", "Test Hub");
        station.addPort(port1);
        station.addPort(port2);
        standardCar = new ElectricVehicle("EV-1", "Alice", 60, 0, 1);
        priorityVan = new ElectricVehicle("EV-2", "Fleet", 80, 0, 10);
        manager = new ChargingManager(new FirstComeFirstServedStrategy());
        manager.addStation(station);
        manager.registerVehicle(standardCar);
        manager.registerVehicle(priorityVan);
    }

    @Test
    void newPortIsAvailable() { assertEquals(PortStatus.AVAILABLE, port1.getStatus()); assertTrue(port1.isAvailable()); }

    @Test
    void assigningPortMarksItReserved() {
        Reservation r = manager.createReservation(standardCar, station, 20, 1);
        r.assignPort(port1);
        assertEquals(PortStatus.RESERVED, port1.getStatus());
        assertFalse(port1.isAvailable());
    }

    @Test
    void priorityStrategyServesHighestPriorityFirstUnderContention() {
        station.getPorts().remove(port2);
        manager.createReservation(standardCar, station, 20, 1);
        manager.createReservation(priorityVan, station, 20, 1);
        manager.setStrategy(new PriorityBasedStrategy());
        List<Reservation> allocated = manager.allocatePorts(station);
        assertEquals(1, allocated.size());
        assertEquals("EV-2", allocated.get(0).getVehicle().getVehicleId());
    }

    @Test
    void chargingUpdatesBatteryLevel() {
        Reservation r = manager.createReservation(standardCar, station, 10, 1);
        r.assignPort(port1);
        ChargingSession s = manager.runSession(r);
        assertEquals(10, s.getDeliveredKwh(), 0.001);
        assertEquals(10, standardCar.getCurrentChargeKwh(), 0.001);
    }

    @Test
    void chargingCapsAtFullCapacity() {
        standardCar.charge(55);
        Reservation r = manager.createReservation(standardCar, station, 40, 1);
        r.assignPort(port1);
        ChargingSession s = manager.runSession(r);
        assertEquals(5, s.getDeliveredKwh(), 0.001);
        assertTrue(standardCar.isFull());
    }

    @Test
    void cannotChargeAlreadyCompletedReservation() {
        Reservation r = manager.createReservation(standardCar, station, 10, 1);
        r.assignPort(port1);
        manager.runSession(r);
        assertThrows(IllegalStateException.class, () -> manager.runSession(r));
    }

    @Test
    void cancellingActiveReservationFreesPort() {
        Reservation r = manager.createReservation(standardCar, station, 10, 1);
        r.assignPort(port1);
        r.cancel();
        assertEquals(PortStatus.AVAILABLE, port1.getStatus());
        assertEquals(ReservationStatus.CANCELLED, r.getStatus());
    }
}
