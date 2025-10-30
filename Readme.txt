# Fleet Management System

## Project Overview

The Fleet Management System is a Java-based command-line application designed to manage a diverse fleet of vehicles. It supports adding, removing, and tracking various vehicle types (Cars, Buses, Trucks, Airplanes, Cargo Ships), simulating journeys, managing fuel, performing maintenance, and generating detailed reports. The system also allows saving and loading fleet data via CSV files for persistence and usability.

### OOP Principles Demonstrated
- **Abstraction**: Via the abstract `Vehicle` class and interfaces like `FuelConsumable`, `Maintainable`, `PassengerCarrier`, etc.
- **Encapsulation**: Internal states are private, with controlled access through methods.
- **Inheritance**: Concrete vehicle types extend `Vehicle`, inheriting shared behavior.
- **Polymorphism**: Different vehicle types are treated as `Vehicle` objects with type-specific behavior.

---

## Features

1. Add Vehicle: Add new vehicles with initial attributes.
2. Remove Vehicle: Remove a vehicle by ID.
3. Start Journey: Simulate a journey for all vehicles over a given distance.
4. Refuel All Vehicles: Refuel fuel-consuming vehicles.
5. Perform Maintenance: Maintain vehicles that meet mileage thresholds.
6. Generate Fleet Report: Show total vehicles, type breakdown, mileage, fuel efficiency, and maintenance status.
7. Search by Type: List vehicles of a specific type.
8. List Needing Maintenance: Show vehicles requiring maintenance.
9. Sort by Max Speed: Sort fleet by speed and display fastest/slowest.
10. Save to File: Save fleet state to CSV.
11. Load from File: Load fleet state from CSV.
12. Display Distinct Models: Show unique model names alphabetically using `TreeSet`.
13. Exit: Terminate the program.
14. Exception Handling: Robust error handling across operations.

---

## Getting Started

### Prerequisites
- Java Development Kit (JDK) 8 or higher
- Java IDE (e.g., IntelliJ, VS Code) or command-line setup

### Setup Instructions
1. **Compile**: Navigate to `src` and run:
   ```bash
   javac Main.java
   ```
2. **Run**: From project root:
   ```bash
   java Main
   ```
3. **IDE**: Run `Main.java` directly.

---

## Project Structure

```
fleet-management-system/
├── src/
│   ├── Main.java
│   ├── fleet/
│   │   └── FleetManager.java
│   ├── vehicles/
│   │   └── Vehicle.java (abstract)
│   ├── concrete/
│   │   ├── Car.java
│   │   ├── Bus.java
│   │   ├── Truck.java
│   │   ├── Airplane.java
│   │   └── CargoShip.java
│   ├── exceptions/
│   │   ├── InvalidOperationException.java
│   │   └── InsufficientFuelException.java
│   └── interfaces/
│       ├── FuelConsumable.java
│       ├── Maintainable.java
│       ├── Navigable.java
├── bin/ (compiled .class files)
└── fleet.csv (example data file)
```

---

## Key Components

- **Vehicle Class**: Abstract base with common properties and abstract methods.
- **Interfaces**:
  - `FuelConsumable`: For refuelable vehicles.
  - `Maintainable`: For vehicles needing maintenance.
  - `PassengerCarrier`, `CargoCarrier`: Declared but not yet used in CLI.
- **FleetManager**: Manages vehicle collection and operations.
- **Exceptions**: Custom exceptions for invalid operations and fuel issues.
- **CSV Persistence**:
  - `save_to_file()`: Serializes fleet to CSV.
  - `load_from_file()`: Deserializes CSV into vehicle objects.
  - CSV format includes common fields and type-specific extras.

---

## Maintenance Logic

Vehicles require maintenance if:
```
currentMileage - lastMaintenanceMileage >= 10000
```
Calling `performMaintenance()` updates `lastMaintenanceMileage`.

---

## CLI Menu

```
1. Add Vehicle
2. Remove Vehicle
3. Start Journey for All Vehicles
4. Refuel All Vehicles
5. Perform Maintenance
6. Generate Fleet Report
7. Search Vehicles by Type
8. List Needing Maintenance
9. Sort by Max Speed
10. Save to File
11. Load from File
12. Display Distinct Models
13. Exit
```

---

## Demo Fleet Setup (Hardcoded)

```java
Car car1 = new Car("C001", "Honda", 180.0, 4);
car1.refuel(50.0);
fleetManager.addVehicle(car1);

Bus bus1 = new Bus("B001", "Volvo Bus", 100.0, 6);
bus1.refuel(100.0);
fleetManager.addVehicle(bus1);

Airplane plane1 = new Airplane("A001", "Boeing 747", 800.0, 10000.0);
plane1.refuel(5000.0);
fleetManager.addVehicle(plane1);

Truck truck1 = new Truck("T001", "AshokLeyland", 100.0, 6);
truck1.refuel(100.0);
fleetManager.addVehicle(truck1);

CargoShip ship1 = new CargoShip("CS001", "Evergreen", 150.0, false);
ship1.refuel(100.0);
fleetManager.addVehicle(ship1);
```

---

## Sample Fleet Report

```
Total Vehicles: 5
Type Breakdown:
  Cars: 1
  Buses: 1
  Trucks: 1
  Airplanes: 1
  Cargo Ships: 1

Fleet Mileage: 0.00 km
Average Fuel Efficiency: 8.40 km/l
Maintenance Status: No vehicles need maintenance
```

---

## Limitations

- No GUI: CLI-only interface
- Unused Interfaces: `CargoCarrier`, `PassengerCarrier` not integrated into CLI
- Exception Coverage: Could be expanded for more granular error handling

---

## Collections Used

- **ArrayList**: For storing vehicles — dynamic sizing, fast access, built-in operations.
- **TreeSet**: For storing and displaying distinct model names in sorted order.

