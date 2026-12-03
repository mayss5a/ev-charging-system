package com.evcharging;

import com.evcharging.model.*;
import com.evcharging.strategy.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class EvChargingGUI extends JFrame {
    private final ChargingManager manager;
    private JTextArea outputArea;
    
    // UI Components
    private JLabel portsLabel;
    private JLabel strategyLabel;

    public EvChargingGUI() {
        // 1. Initialize Backend Logic
        manager = new ChargingManager(new FirstComeFirstServedStrategy());
        
        ChargingStation station = new ChargingStation("S1", "Downtown Hub");
        station.addPort(new ChargingPort("P1", 50));
        station.addPort(new ChargingPort("P2", 22));
        manager.addStation(station);
        
        manager.registerVehicle(new ElectricVehicle("EV-001", "Alice", 60, 20, 1));
        manager.registerVehicle(new ElectricVehicle("EV-002", "Bob (Fleet)", 80, 30, 10));
        manager.registerVehicle(new ElectricVehicle("EV-003", "Carol", 50, 10, 1));

        // 2. Setup Main Window
        setTitle("Smart EV Charging Management System");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(30, 30, 30));

        // 3. Create Top Header Panel
        JPanel headerPanel = new JPanel(new GridLayout(1, 2));
        headerPanel.setBackground(new Color(45, 45, 45));
        headerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        portsLabel = new JLabel("Available Ports: 2/2");
        portsLabel.setForeground(Color.WHITE);
        portsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        strategyLabel = new JLabel("Current Strategy: First-Come-First-Served");
        strategyLabel.setForeground(new Color(0, 255, 128));
        strategyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        headerPanel.add(portsLabel);
        headerPanel.add(strategyLabel);
        add(headerPanel, BorderLayout.NORTH);

        // 4. Create Output Console (Center)
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setBackground(new Color(20, 20, 20));
        outputArea.setForeground(new Color(0, 200, 255));
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        outputArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // 5. Create Control Panel (Bottom)
        JPanel controlPanel = new JPanel();
        controlPanel.setBackground(new Color(45, 45, 45));
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 15));

        JButton runBtn = createButton("Run Full Simulation", new Color(0, 153, 255));
        runBtn.addActionListener(e -> runFullSimulation());

        JButton fcfsBtn = createButton("Switch to FCFS", new Color(255, 165, 0));
        fcfsBtn.addActionListener(e -> switchStrategy(new FirstComeFirstServedStrategy()));

        JButton priorityBtn = createButton("Switch to Priority", new Color(255, 50, 50));
        priorityBtn.addActionListener(e -> switchStrategy(new PriorityBasedStrategy()));

        JButton clearBtn = createButton("Clear Log", new Color(100, 100, 100));
        clearBtn.addActionListener(e -> outputArea.setText(""));

        controlPanel.add(runBtn);
        controlPanel.add(fcfsBtn);
        controlPanel.add(priorityBtn);
        controlPanel.add(clearBtn);
        add(controlPanel, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Fix for Windows rendering buttons as white
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        return btn;
    }

    private void switchStrategy(ChargingStrategy strategy) {
        manager.setStrategy(strategy);
        strategyLabel.setText("Current Strategy: " + strategy.getStrategyName());
        outputArea.append("\n>>> Strategy changed to: " + strategy.getStrategyName() + "\n");
    }

    private void runFullSimulation() {
        outputArea.setText(""); // Clear previous
        outputArea.append("====== SMART EV CHARGING MANAGEMENT SYSTEM ======\n\n");
        
        // 1. Force reset ports to available for a fresh simulation
        for (ChargingPort p : manager.getStations().get(0).getPorts()) {
            p.setStatus(com.evcharging.enums.PortStatus.AVAILABLE);
        }

        // 2. Clear all old reservations so we start fresh
        manager.getAllReservations().clear();

        outputArea.append("--- SCENARIO 1: Port Contention ---\n");
        
        // Create 3 fresh reservations (2 ports, so 1 will wait)
        manager.createReservation(manager.getVehicles().get(0), manager.getStations().get(0), 40, 1);
        manager.createReservation(manager.getVehicles().get(1), manager.getStations().get(0), 50, 1);
        manager.createReservation(manager.getVehicles().get(2), manager.getStations().get(0), 30, 1);

        List<Reservation> allocated = manager.allocatePorts(manager.getStations().get(0));
        outputArea.append("Allocated with " + manager.getStrategy().getStrategyName() + ":\n");
        
        for (Reservation r : allocated) {
            outputArea.append("  > " + r + " -> port " + r.getAssignedPort().getPortId() + "\n");
        }
        
        int waiting = manager.getPendingForStation(manager.getStations().get(0)).size();
        outputArea.append("  ... Waiting: " + waiting + "\n\n");

        outputArea.append("--- SCENARIO 2: Cancellation ---\n");
        List<Reservation> stillWaiting = manager.getPendingForStation(manager.getStations().get(0));
        if (!stillWaiting.isEmpty()) {
            Reservation w = stillWaiting.get(0);
            outputArea.append("Cancelling " + w.getReservationId() + " for " + w.getVehicle().getVehicleId() + "\n");
            manager.cancelReservation(w);
            outputArea.append("  X Status now: " + w.getStatus() + "\n\n");
        } else {
            outputArea.append("  No reservations waiting to be cancelled.\n\n");
        }

        outputArea.append("--- SCENARIO 3: Charging Sessions ---\n");
        for (Reservation r : manager.getAllReservations()) {
            if (r.getStatus() == com.evcharging.enums.ReservationStatus.ACTIVE) {
                outputArea.append("Running session for " + r.getReservationId() + " (" + r.getVehicle().getVehicleId() + ")\n");
                ChargingSession cs = manager.runSession(r);
                outputArea.append(String.format("  * Delivered %.2f kWh. Vehicle now: %.1f%% charged\n", 
                        cs.getDeliveredKwh(), r.getVehicle().getChargePercentage()));
            }
        }
        
        outputArea.append("\n" + manager.buildReport().render());
        portsLabel.setText("Available Ports: " + manager.getStations().get(0).getAvailablePortCount() + "/" + manager.getStations().get(0).getTotalPorts());
    }

    public static void main(String[] args) {
        // Set Look and Feel to system default for a modern OS-native look
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new EvChargingGUI().setVisible(true);
        });
    }
}