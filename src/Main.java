import fleet.FleetManager;
import vehicles.Vehicle; 
import concrete.Car;
import concrete.Bus;
import concrete.Truck;
import concrete.Airplane;
import concrete.CargoShip;
import exceptions.InvalidOperationException;

import java.io.IOException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final FleetManager fleetManager = new FleetManager();

    public static void main(String[] args) {
        System.out.println("Welcome to the Fleet Management System!");
         
        // DEMO VEHICLES
        try {
            System.out.println("--- Setting up initial fleet for demo ---");
            Car car1 = new Car("C001", "Honda", 180.0, 4);
            car1.refuel(50.0);
            fleetManager.addVehicle(car1);
            
            Bus bus1 = new Bus("B001", "Volvo Bus", 100.0, 6);
            bus1.refuel(100.0);
            fleetManager.addVehicle(bus1);

            Airplane plane1 = new Airplane("A001", "Boeing 747", 800.0, 10000.0);
            plane1.refuel(5000.0);
            fleetManager.addVehicle(plane1);

            Truck truck1 = new Truck("T001", "AshokLeyland",100.0, 6);
            truck1.refuel(100.0);
            fleetManager.addVehicle(truck1);

            CargoShip ship1 = new CargoShip("CS001", "Evergreen", 150.0, false);
            ship1.refuel(100.0);
            fleetManager.addVehicle(ship1);
            
            System.out.println("Demo setup complete.\n");
            
        }
        catch (InvalidOperationException e) { 
            System.err.println("ERROR IN DEMO SETUP: " + e.getMessage());
        } 
        catch (Exception e) {
            System.err.println("ERROR IN DEMO SETUP: " + e.getMessage());
        }

        boolean running = true;
        while (running) {
            displayMenu();
            System.out.print("Enter your choice: ");
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); 

                if(choice ==1){
                    addVehicleCli();
                }
                else if(choice ==2){
                    removeVehicleCli();
                }
                else if(choice==3){
                    startJourneysCli();
                }
                else if(choice ==4){
                    refuelAllCli();
                }
                else if( choice ==5){
                    fleetManager.MaintainAll();
                }
                else if(choice ==6){
                    System.out.println(fleetManager.generateReport());
                }
                else if(choice ==7){
                    searchByTypeCli();
                }
                else if(choice ==8){
                    listMaintenanceNeedsCli();
                }
                else if(choice ==9){
                    fleetManager.SortByMaxspeed();
                    System.out.println("Fleet sorted by Maxspeed.");
                }
                else if( choice ==10){
                    saveFleetCli();
                }
                else if( choice ==11){
                    loadFleetCli();
                }
                else if(choice==12){
                    fleetManager.displayDistinctSortedModels();
                }
                else if(choice ==13){
                    running = false;
                    System.out.println("Program Ended");
                    break;
                }
                else{
                    System.out.println("Invalid choice. Choose Again");
                }
            }
            catch (InputMismatchException e) {
                System.out.println("Invalid input. Enter a valid number.");
                scanner.nextLine(); // Clear the invalid input from the scanner
            }
            catch (Exception e) {
                System.out.println("ERROR OCCURRED: " + e.getMessage());
            }
        }
    }

    private static void displayMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Add Vehicle");
        System.out.println("2. Remove Vehicle");
        System.out.println("3. Start Journey for All Vehicles");
        System.out.println("4. Refuel All Vehicles");
        System.out.println("5. Perform Maintenance on All Eligible Vehicles");
        System.out.println("6. Generate Fleet Report");
        System.out.println("7. Search Vehicles by Type");
        System.out.println("8. List Vehicles Needing Maintenance");
        System.out.println("9. Sort Fleet by Max Speed");
        System.out.println("10. Save Fleet to File");
        System.out.println("11. Load Fleet from File");
        System.out.println("12. Display Distinct Vehicle Models (Alphabetical)");
        System.out.println("13. Exit");
    }

    private static void addVehicleCli() {
        System.out.println("Enter vehicle details to add:");
        try {
            System.out.print("Enter vehicle type (Car, Bus, Truck, Airplane, CargoShip): ");
            String type = scanner.nextLine();

            System.out.print("ID: ");
            String id = scanner.nextLine();

            System.out.print("Model: ");
            String model = scanner.nextLine();

            System.out.print("Max Speed: ");
            double maxSpeed = scanner.nextDouble();

            Vehicle newVehicle = null;
            switch (type.toLowerCase()) {
                case "car":
                    newVehicle = new Car(id, model, maxSpeed, 4);
                    break;
                case "bus":
                    newVehicle = new Bus(id, model, maxSpeed, 6);
                    break;
                case "truck":
                    newVehicle = new Truck(id, model, maxSpeed, 6);
                    break;
                case "airplane":
                    System.out.print("Max Altitude: ");
                    double maxAltitude = scanner.nextDouble();
                    scanner.nextLine();
                    newVehicle = new Airplane(id, model, maxSpeed, maxAltitude);
                    break;
                case "cargoship":
                    System.out.print("Has Sail (true/false): ");
                    boolean hasSail = scanner.nextBoolean();
                    newVehicle = new CargoShip(id, model, maxSpeed, hasSail);
                    scanner.nextLine();//clears the buffer beacuse nextBoolean does not consume /n
                    break;
                default:
                    System.out.println("Incorrect vehicle type.");
                    return;
            }

            if (newVehicle != null) {
                fleetManager.addVehicle(newVehicle);
                System.out.println("Vehicle " + id + " added successfully.");
            }

        }
        catch (InvalidOperationException e) {
            System.err.println("Failed to add vehicle: " + e.getMessage());
        }
        catch (InputMismatchException e) {
            System.err.println("Invalid input.Try again");
            scanner.nextLine();
        }
    }
    
    private static void removeVehicleCli() {
        System.out.print("Enter the ID of the vehicle to remove: ");
        String idToRemove = scanner.nextLine();
        try {
            fleetManager.removeVehicle(idToRemove);
            System.out.println("Vehicle " + idToRemove + " removed successfully.");
        }
        catch (InvalidOperationException e) {
            System.err.println("Failed to remove vehicle: " + e.getMessage());
        }
    }

    private static void startJourneysCli() {
        System.out.print("Enter distance for the journey: ");
        try {
            double distance = scanner.nextDouble();
            scanner.nextLine();
            fleetManager.startAllJourneys(distance);
        }
        catch (InputMismatchException e) {
            System.err.println("Incorrect input. Try again.");
            scanner.nextLine();
        }
    }

    private static void refuelAllCli() {
        System.out.print("Enter amount of fuel: ");
        try {
            double amount = scanner.nextDouble();
            scanner.nextLine(); 

            fleetManager.RefuelAll(amount); 

        }
        catch (InputMismatchException e) {
            System.err.println("Incorrect input. Enter valid amount.");
            scanner.nextLine(); 
        }
        catch (InvalidOperationException e) {
           System.err.println("Refuelling failed: " + e.getMessage()); // This catch handles the error from refuelAll() in fleetmanager
        }
    }

    private static void searchByTypeCli() {
        System.out.print("Enter type to search for (e.g., Car, Truck, Airplane, Bus, etc): ");
        String searchType = scanner.nextLine();
        Class<?> targetClass = null;

        try {
            switch (searchType.toLowerCase()) {
                case "car": targetClass = Car.class; break;
                case "bus": targetClass = Bus.class; break;
                case "truck": targetClass = Truck.class; break;
                case "airplane": targetClass = Airplane.class; break;
                case "cargoship": targetClass = CargoShip.class; break;
                default:
                    System.out.println("Unknown search type.");
                    return;
            }

            List<Vehicle> results = fleetManager.searchByType(targetClass);
            System.out.println("Found " + results.size() + " vehicle of type " + searchType + ":");
            for (Vehicle v : results) {
                System.out.println("  - " + v.getId() + ", Model: " + v.getModel());
            }
        } 
        catch (Exception e) {
            System.err.println("An error occurred during search: " + e.getMessage());
        }
    }
    
    private static void listMaintenanceNeedsCli() {
        List<Vehicle> needy = fleetManager.getVehiclesNeedingMaintenance();
        if (needy.isEmpty()) {
            System.out.println("No vehicles currently need maintenance.");
        } 
        else {
            System.out.println("Vehicles needing maintenance:");
            for (Vehicle v : needy) {
                System.out.println("  - ID: " + v.getId() + ", Model: " + v.getModel());
            }
        }
    }

    private static void saveFleetCli() {
        System.out.print("Enter CSV Filename (e.g., fleet.csv): ");
        String filename = scanner.nextLine();
        try {
            fleetManager.save_to_file(filename);
            System.out.println("Fleet saved successfully to " + filename);
        } catch (IOException e) {
            System.err.println("Error saving fleet: " + e.getMessage());
        }
    }

    private static void loadFleetCli() {
        System.out.print("Enter filename (e.g: fleet.csv): ");
        String filename = scanner.nextLine();
        try {
            fleetManager.load_from_file(filename);
            System.out.println("Fleet loaded successfully from " + filename + ".");
            System.out.println("\n--- Current Fleet Report ---");
            System.out.println(fleetManager.generateReport()); // Show report after loading
        } catch (IOException e) {
            System.err.println("Error loading fleet: " + e.getMessage());
        }
    }
}