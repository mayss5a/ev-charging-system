# Smart Electric Vehicle Charging Management System

##  Project Overview
This project is a Java-based simulation of an Electric Vehicle (EV) charging infrastructure, developed for the Object-Oriented Programming (OOP) course. It demonstrates core OOP principles by managing charging stations, vehicles, port reservations, and real-time charging sessions. 

The application features both a console-based demonstration and a modern Graphical User Interface (GUI) built with Java Swing.

##  Features
- **Manage Vehicles:** Register standard EVs and priority vehicles (e.g., emergency fleets).
- **Manage Infrastructure:** Create charging stations containing multiple charging ports with varying power outputs.
- **Reservations:** Create, cancel, and inspect charging reservations.
- **Charging Simulation:** Simulate charging sessions based on port power, time, and vehicle battery capacity.
- **Dynamic Allocation Strategies:** 
  - *First-Come-First-Served (FCFS)*
  - *Priority-Based Allocation*
- **Reporting:** Generate utilization reports showing total energy delivered and port availability.
- **Interactive GUI:** A fully functional Swing interface that allows users to run simulations and switch strategies on the fly.

## Object-Oriented Design (OOP Concepts Used)
This project strictly adheres to sound OOP design principles:
- **Encapsulation:** Data and behaviors are safely kept inside their respective classes (e.g., `Vehicle`, `ChargingPort`).
- **Inheritance:** `ElectricVehicle` extends the abstract class `Vehicle`, sharing common properties while adding specialized behaviors.
- **Polymorphism & Interfaces:** The `ChargingStrategy` interface allows the `ChargingManager` to dynamically switch between different allocation algorithms at runtime.
- **Composition:** A `ChargingStation` *has-a* list of `ChargingPort` objects. 
- **Strategy Pattern:** Used to decouple the allocation algorithm from the manager.

## Project Structure
- `src/main/java/com/evcharging/model/` - Core domain entities (Vehicles, Ports, Stations, Managers).
- `src/main/java/com/evcharging/strategy/` - Allocation strategies (FCFS and Priority).
- `src/main/java/com/evcharging/enums/` - Enumerations for statuses (PortStatus, ReservationStatus).
- `src/main/java/com/evcharging/report/` - Utilization reporting logic.
- `src/main/java/com/evcharging/EvChargingGUI.java` - The graphical user interface.
- `src/test/java/com/evcharging/ChargingSystemTest.java` - JUnit 5 test suite for edge cases and battery logic.

## How to Run
1. Ensure you have Java 17 (or higher) and Maven installed.
2. Clone the repository.
3. Open the project in your IDE (VS Code, IntelliJ, etc.).
4. To run the GUI: Open `EvChargingGUI.java` and run the `main` method.
5. To run the tests: Execute `mvn test` in the terminal or use the Test Runner in your IDE.

##  Author
* **[Mayssa Tekaya]** - *TBS Student*

##  License
This project is for educational purposes as part of the OOP curriculum.