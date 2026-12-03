package com.evcharging.model;

import com.evcharging.enums.PortStatus;

public class ChargingPort {
    private final String portId;
    private final double maxPowerKw;
    private PortStatus status;
    private ChargingSession currentSession;

    public ChargingPort(String portId, double maxPowerKw) {
        if (portId == null || portId.isBlank()) throw new IllegalArgumentException("Port ID cannot be empty");
        if (maxPowerKw <= 0) throw new IllegalArgumentException("Max power must be positive");
        this.portId = portId;
        this.maxPowerKw = maxPowerKw;
        this.status = PortStatus.AVAILABLE;
    }

    public String getPortId() { return portId; }
    public double getMaxPowerKw() { return maxPowerKw; }
    public PortStatus getStatus() { return status; }
    public void setStatus(PortStatus status) { this.status = status; }
    public boolean isAvailable() { return status == PortStatus.AVAILABLE; }
    public ChargingSession getCurrentSession() { return currentSession; }

    public ChargingSession startSession(Reservation reservation, double requestedKwh, double hours) {
        if (!isAvailable()) throw new IllegalStateException("Port " + portId + " is not available");
        this.currentSession = new ChargingSession(reservation, this, requestedKwh, hours);
        this.status = PortStatus.OCCUPIED;
        return currentSession;
    }

    public void endSession() {
        if (currentSession != null) {
            currentSession.complete();
            currentSession = null;
        }
        this.status = PortStatus.AVAILABLE;
    }

    @Override
    public String toString() { return String.format("Port[%s, %.1f kW, %s]", portId, maxPowerKw, status); }
}