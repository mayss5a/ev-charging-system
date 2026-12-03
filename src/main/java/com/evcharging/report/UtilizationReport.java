package com.evcharging.report;

import com.evcharging.model.ChargingSession;
import com.evcharging.model.ChargingStation;
import java.util.List;

public class UtilizationReport {
    private final List<ChargingStation> stations;
    private final List<ChargingSession> sessions;
    private final String strategyName;

    public UtilizationReport(List<ChargingStation> stations, List<ChargingSession> sessions, String strategyName) {
        this.stations = stations;
        this.sessions = sessions;
        this.strategyName = strategyName;
    }

    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== UTILIZATION REPORT =====\n");
        sb.append("Allocation strategy: ").append(strategyName).append("\n\n");
        sb.append("--- Stations ---\n");
        for (ChargingStation s : stations) {
            sb.append(String.format("%s: %d/%d ports available, utilization %.1f%%%n",
                    s.getName(), s.getAvailablePortCount(), s.getTotalPorts(), s.getUtilizationRate() * 100));
        }
        sb.append("\n--- Completed Sessions ---\n");
        double totalDelivered = 0;
        for (ChargingSession cs : sessions) {
            sb.append(cs).append("\n");
            totalDelivered += cs.getDeliveredKwh();
        }
        sb.append(String.format("%nTotal sessions: %d%n", sessions.size()));
        sb.append(String.format("Total energy delivered: %.2f kWh%n", totalDelivered));
        return sb.toString();
    }
}