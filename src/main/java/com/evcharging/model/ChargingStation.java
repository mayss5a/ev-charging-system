package com.evcharging.model;

import com.evcharging.enums.PortStatus;
import java.util.ArrayList;
import java.util.List;

public class ChargingStation {
    private final String stationId;
    private final String name;
    private final List<ChargingPort> ports;

    public ChargingStation(String stationId, String name) {
        this.stationId = stationId;
        this.name = name;
        this.ports = new ArrayList<>();
    }

    public String getStationId() { return stationId; }
    public String getName() { return name; }
    public List<ChargingPort> getPorts() { return ports; }

    public void addPort(ChargingPort port) {
        if (port == null) throw new IllegalArgumentException("Port cannot be null");
        ports.add(port);
    }

    public List<ChargingPort> getAvailablePorts() {
        List<ChargingPort> available = new ArrayList<>();
        for (ChargingPort p : ports) {
            if (p.isAvailable()) available.add(p);
        }
        return available;
    }

    public int getTotalPorts() { return ports.size(); }
    public int getAvailablePortCount() { return getAvailablePorts().size(); }

    public double getUtilizationRate() {
        if (ports.isEmpty()) return 0;
        int occupied = 0;
        for (ChargingPort p : ports) {
            if (p.getStatus() == PortStatus.OCCUPIED) occupied++;
        }
        return (double) occupied / ports.size();
    }
}