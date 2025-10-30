package fleet;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.FileReader;

import java.io.IOException;

import concrete.Airplane;
import concrete.Bus;
import concrete.Car;
import concrete.CargoShip;
import concrete.Truck;

import vehicles.Vehicle;

import java.util.ArrayList;
import java.util.Collections;
import exceptions.InvalidOperationException;
import interfaces.FuelConsumable;
import interfaces.Maintainable;

public class FleetManager {

    // To store vehicles I have used ArrayList class from List Interface. Reasons for this selection are the following:
    // 1. ArrayList has dynamic size.
    // 2. It has many useful built-in functions for adding, removing and other operations on objects stored inside it.
    // 3. Fast and efficient retrieval of objects.
    private List<Vehicle> fleet = new ArrayList<>();

    public void addVehicle(Vehicle v) throws InvalidOperationException {
        for (Vehicle iteratorvehicle : fleet) {
            if (iteratorvehicle.getId().equals(v.getId())) {
                throw new InvalidOperationException("Vehicle with ID " + v.getId() + " already exists in the fleet.");
            }
        }
        fleet.add(v);
    }

    public void removeVehicle(String id) throws InvalidOperationException {
        for (Vehicle iteratorvehicle : fleet) {
            if (iteratorvehicle.getId().equals(id)) {
                fleet.remove(iteratorvehicle);
                return;
            }
        }
        throw new InvalidOperationException("Vehicle with ID " + id + " not found in the fleet.");
    }

    public void startAllJourneys(double distance) {
        if (distance < 0) {
            System.out.println("Distance cannot be negative");
            return;
        }
        for (Vehicle iteratorvehicle : fleet) {
            try {
                iteratorvehicle.move(distance);
            } catch (Exception e) {
                System.out.println("Journey failed for vehicle ID " + iteratorvehicle.getId() + ": " + e.getMessage());
            }
        }
    }

    public double TotalFuelConsumption(double distance) {
        double sum = 0.0;
        for (Vehicle v : fleet) {
            if (v instanceof interfaces.FuelConsumable) { // because not all vehicles are fuelconsumable like cargoship
                interfaces.FuelConsumable fc = (interfaces.FuelConsumable) v; // cast vehicle into fuel consumable fc
                try {
                    sum += fc.consumeFuel(distance);
                } catch (Exception e) {
                    System.out.println(
                            "Fuel consumption calculation failed for vehicle ID " + v.getId() + ": " + e.getMessage());
                }
            }
        }
        return sum;
    }

    public void RefuelAll(double amount) throws InvalidOperationException {
        if (amount <= 0) {
            throw new InvalidOperationException("Amount of fuel to refuel cannot be negative");
        }
        System.out.println("Initiating Refueling for all eligible vehicle");
        boolean anyrefueled = false;
        for (Vehicle v : fleet) {
            if (v instanceof FuelConsumable) {
                interfaces.FuelConsumable fc = (interfaces.FuelConsumable) v;
                try {
                    fc.refuel(amount);
                    System.out.println("successfully refueled " + v.getModel() + " ID: " + v.getId() + " by amount "
                            + amount + " liters");
                    anyrefueled = true;
                } catch (InvalidOperationException e) {
                    System.out.println("Refueling failed for " + v.getModel() + " ID: " + v.getId() + " by amount "
                            + amount + " liters");
                }
            }
        }

        if (!anyrefueled) {
            System.out.println("No existing vehicle eligible for refueling");
        }
        System.out.println("Refueling process completed");
    }

    public void MaintainAll() {
        for (Vehicle v : fleet) {
            if (v instanceof interfaces.Maintainable) { // checks if v is maintainable, though they all are
                interfaces.Maintainable m = (interfaces.Maintainable) v; // cast it to maintainable m
                if (m.needsMaintenance()) {
                    m.performMaintenance();
                }
            }
        }
    }

    public List<Vehicle> searchByType(Class<?> type) { // search by ONLY BY concrete class type like by car, airplane etc.
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle v : fleet) {
            if (type.isInstance(v)) {
                result.add(v);
            }
        }
        return result;
    }

    // Assignment-2 Task
    // To display the distinct model names of vehicles stored inside the fleet , I have used TreeSet from Set interface because:
    // 1. TreeSeet automatically sorts elements in ascending order.
    public void displayDistinctSortedModels() {
        if (fleet.isEmpty()) {
            System.out.println("Fleet is empty, no models to display.");
            return;
        }

        // A TreeSet automatically sorts elements based on their natural order (for String, it's alphabetical)
        Set<String> distinctModels = new TreeSet<>();

        for (Vehicle v : fleet) {
            distinctModels.add(v.getModel()); // Add each vehicle's model
        }

        System.out.println("\n--- Distinct Vehicle Models (Alphabetical Order) ---");
        if (distinctModels.isEmpty()) {
            System.out.println("No distinct models found.");
        } else {
            for (String model : distinctModels) {
                System.out.println("- " + model);
            }
        }
    }

    // Assignment-2 Task
    public void SortByMaxspeed() {
        Collections.sort(fleet);
        System.out.println("Vehicle Fleet sorted based on Max Speed.");
        Vehicle fastest = Collections.min(fleet);
        Vehicle slowest = Collections.max(fleet);
        System.out.println("MaxSpeed Vehicle: " + fastest.getId() + "," + fastest.getModel() + ","
                + fastest.getMaxSpeed() + "Km/h");
        System.out.println("MinSpeed Vehicle: " + slowest.getId() + "," + slowest.getModel() + ","
                + slowest.getMaxSpeed() + "Km/h");

    }

    public List<Vehicle> getVehiclesNeedingMaintenance() {
        List<Vehicle> VehicleWNM = new ArrayList<>();
        for (Vehicle v : fleet) {
            if (v instanceof Maintainable) {
                Maintainable m = (Maintainable) v;
                if (m.needsMaintenance()) {
                    VehicleWNM.add(v);
                }
            }
        }
        return VehicleWNM;
    }

    // Generate Fleet Report
    public String generateReport() {
        StringBuilder report = new StringBuilder(); // to get the output as a common string

        report.append("===== Fleet Report =====\n \n");

        report.append("Total Number of Vehicles in fleet: ").append(fleet.size()).append("\n \n");

        // Number of vehicles by type
        report.append("Vehicle Type Breakdown:\n");
        report.append("  Number of Cars: ").append(searchByType(Car.class).size()).append("\n");
        report.append("  Number of Buses: ").append(searchByType(Bus.class).size()).append("\n");
        report.append("  Number of Trucks: ").append(searchByType(Truck.class).size()).append("\n");
        report.append("  Number of Airplanes: ").append(searchByType(Airplane.class).size()).append("\n");
        report.append("  Number of Cargo Ships: ").append(searchByType(CargoShip.class).size()).append("\n");
        report.append("\n");

        // Fleet statistics like mileage, efficiency
        report.append("Fleet Statistics:\n");
        double total_fuel_efficiency = 0.0;
        int num_fuelvehicle = 0;
        double total_fleet_mileage = 0.0;

        for (Vehicle v : fleet) {
            total_fleet_mileage += v.getCurrentMileage();
            if (v instanceof FuelConsumable) {
                total_fuel_efficiency += v.calculateFuelEfficiency();
                num_fuelvehicle++;
            }
        }

        report.append("  Total fleet mileage: ").append(String.format("%.2f", total_fleet_mileage)).append(" km\n");

        double average_efficiency = 0.0;
        if (num_fuelvehicle > 0) {
            average_efficiency = total_fuel_efficiency / num_fuelvehicle;
        }
        report.append("  Average fuel efficiency (Fuel-Powered Vehicles): ")
                .append(String.format("%.2f", average_efficiency)).append(" km/l\n");
        report.append("\n");

        // Maintenance Status
        report.append("Maintenance Status:\n");
        List<Vehicle> needyVehicles = getVehiclesNeedingMaintenance();
        if (needyVehicles.isEmpty()) {
            report.append("  No vehicles currently need maintenance.\n");
        } else {
            report.append("  Vehicles requiring maintenance:\n");
            for (Vehicle v : needyVehicles) {
                report.append("    - ID: ").append(v.getId()).append(", Model: ").append(v.getModel()).append("\n");
            }
        }
        report.append("\n");

        report.append("===== End of Report =====\n");

        return report.toString();

    }

    // To Save content into the CSV File
    // Type,ID,Model,MaxSpeed,CurrentMileage,lastmileage,CurrentFuelLevel, ExtraParam[only for airplane and cargoship]

    public void save_to_file(String filename) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) { // it ensure that buffer get automatically closed when try block finishes 
            for (Vehicle v : fleet) {
                String data = getfleetdata(v);
                writer.write(data);
                writer.write("\n");
            }
            System.out.println("Saved to File Successfully");
        }
    }

    // data which is to be saved in csv file
    public String getfleetdata(Vehicle v) {
        StringBuilder dat = new StringBuilder();

        // Common fields for ALL vehicles (now 7 fields, indices 0-6)
        dat.append(v.getClass().getSimpleName()).append(","); // Index 0: Type
        dat.append(v.getId()).append(",");                     // Index 1: ID
        dat.append(v.getModel()).append(",");                  // Index 2: Model
        dat.append(String.format("%.2f", v.getMaxSpeed())).append(","); // Index 3: Max Speed
        dat.append(String.format("%.2f", v.getCurrentMileage())).append(","); // Index 4: Current Mileage
        dat.append(String.format("%.2f", v.getLastMileage())).append(","); // Index 5: Last Maintenance Mileage

        // Fuel Level is now at Index 6
        double fuelLevel = (v instanceof FuelConsumable) ? ((FuelConsumable) v).getFuelLevel() : 0.0;
        dat.append(String.format("%.2f", fuelLevel));

        // Append the 8th field ONLY for specialized vehicles
        if (v instanceof Airplane) {
            dat.append(",").append(((Airplane) v).getMaxAltitude());
        } else if (v instanceof CargoShip) {
            dat.append(",").append(((CargoShip) v).getHasSail());
        }

        return dat.toString();
    }

    public void load_from_file(String filename) throws IOException {
        this.fleet.clear();
        int lnum = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) { // it ensure that buffer get automatically closed when try block finishes
            String line;
            while ((line = reader.readLine()) != null) {
                lnum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    Vehicle loadedVehicle = make_vehicle(line);
                    this.fleet.add(loadedVehicle);
                } catch (Exception e) {
                    System.err.println("Error in parsing line " + lnum + ": " + line + " - " + e.getMessage());
                }
            }
            System.out.println("loaded successfully");
        } catch (IOException e) {
            System.out.println("error reading the file: " + filename);
            throw e;
        }
    }

    private Vehicle make_vehicle(String dataLine) throws InvalidOperationException, NumberFormatException {
        String[] parts = dataLine.split(",");

        // All vehicles now have at least 7 common fields.
        if (parts.length < 7) {
            throw new InvalidOperationException("Malformed data line: Expected at least 7 fields. Line: " + dataLine);
        }

        // Parse common properties from their new fixed positions
        String type = parts[0];
        String id = parts[1];
        String model = parts[2];
        double maxSpeed = Double.parseDouble(parts[3]);         // Index 3 is MaxSpeed
        double currentMileage = Double.parseDouble(parts[4]);     // Index 4 is CurrentMileage
        double lastMileage = Double.parseDouble(parts[5]);        // SHIFTED: Index 5 is now LastMaintenanceMileage
        double currentFuel = Double.parseDouble(parts[6]);        // SHIFTED: Index 6 is now CurrentFuel

        Vehicle vehicle = null;

        // Type-specific attributes now start from index 7
        switch (type) {
            case "Car":
                vehicle = new Car(id, model, maxSpeed, 4); // Hardcoded 4 wheels
                break;
            case "Bus":
                vehicle = new Bus(id, model, maxSpeed, 4);
                break;
            case "Truck":
                vehicle = new Truck(id, model, maxSpeed, 6); // Hardcoded 6 capacity/wheels
                break;
            case "Airplane":
                if (parts.length < 8) throw new InvalidOperationException("Missing max altitude for Airplane: " + dataLine);
                double maxAltitude = Double.parseDouble(parts[7]);
                vehicle = new Airplane(id, model, maxSpeed, maxAltitude);
                break;
            case "CargoShip":
                if (parts.length < 8) throw new InvalidOperationException("Missing hasSail status for CargoShip: " + dataLine);
                boolean hasSail = Boolean.parseBoolean(parts[7]);
                vehicle = new CargoShip(id, model, maxSpeed, hasSail);
                break;
            default:
                throw new InvalidOperationException("Unknown vehicle type '" + type + "' on line: " + dataLine);
        }

        if (vehicle != null) {
            vehicle.setCurrentMileage(currentMileage);// set the current mileage
            vehicle.setLastMileage(lastMileage); // Set the last maintenance mileage

            if (vehicle instanceof FuelConsumable) {
                try {
                    // Set the fuel level by refueling the vehicle from empty
                    ((FuelConsumable) vehicle).refuel(currentFuel);
                } catch (Exception e) {
                    System.err.println(
                            "Warning: Could not set fuel for vehicle " + id + " during load. " + e.getMessage());
                }
            }
        }
        return vehicle;
    }
}
