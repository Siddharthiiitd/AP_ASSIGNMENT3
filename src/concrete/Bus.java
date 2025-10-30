package concrete;
import vehicles.LandVehicle;
import interfaces.FuelConsumable;
import interfaces.PassengerCarrier;
import interfaces.Maintainable;
import interfaces.CargoCarrier;
import exceptions.InsufficientFuelException;
import exceptions.InvalidOperationException;
import exceptions.OverloadException;
 

public class Bus extends LandVehicle implements FuelConsumable, PassengerCarrier, Maintainable, CargoCarrier {
    private double fuelLevel;
    private int passengerCapacity;
    private int currentPassengers;
    private boolean maintenanceNeeded;
    private double cargoCapacity;
    private double currentCargo;

    public Bus(String id, String model, double maxSpeed, int numWheels) {
        super(id, model, maxSpeed, numWheels);
        this.fuelLevel = 0.0;
        this.passengerCapacity = 50;
        this.currentPassengers = 0;
        this.maintenanceNeeded = false;
        this.cargoCapacity = 500.0; // in kg
        this.currentCargo = 0.0;
    }
    
    @Override // method from Vehicle class
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) {
            throw new InvalidOperationException(" Distance cannot be negative.");
        }

        try {
            double fuelConsumed = consumeFuel(distance);
            System.out.print("Bus, ID: "+ getId());
            System.out.println(" -> Transporting passenger and cargo, consuming " + fuelConsumed + " liters of fuel.");
            super.setCurrentMileage(getCurrentMileage() + distance);
        } catch (InsufficientFuelException e) {
            System.out.println("Move failed: " + e.getMessage());
            throw e; 
        }
    }
    
    public double calculateFuelEfficiency() {
        return 10.0; // Km/liter
    }

    // methods from fuelconsumable interface

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException{
        double fuelNeeded = distance/ calculateFuelEfficiency();
        if( fuelNeeded > this.fuelLevel){
            throw new InsufficientFuelException("Not enough fuel to complete journey");
        }
        this.fuelLevel = this.fuelLevel - fuelNeeded;
        return fuelNeeded;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount < 0) {
            throw new InvalidOperationException("amount to refuel cannot be negative");
        }
        this.fuelLevel += amount;
    }

    @Override
    public double getFuelLevel() {
        return this.fuelLevel;
    }

    //methods from PassengerCarrier Interface
    @Override
    public void boardPassengers(int count) throws OverloadException, InvalidOperationException {
        if (this.currentPassengers + count > this.passengerCapacity) {
            throw new OverloadException("capacity exceeded");
        } else if (count < 0) {
            throw new InvalidOperationException("count cannot be negative");
        }
        this.currentPassengers += count;
    }

    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException {
        if (count < 0) {
            throw new InvalidOperationException("count cannot be negative");
        } else if (count > this.currentPassengers) {
            throw new InvalidOperationException("not enough passengers to disembark");
        }
        this.currentPassengers -= count;
    }

    @Override
    public int getCurrentPassengers() {
        return this.currentPassengers;
    }

    @Override
    public int getPassengerCapacity() {
        return this.passengerCapacity;
    }

    // methods from CargoCarrier Interface
    @Override
    public void loadCargo(double weight) throws OverloadException{
        if( this.currentCargo + weight > this.cargoCapacity){
            throw new OverloadException("bus capacity exceeded");
        }
        else if( weight < 0){
            throw new OverloadException("weight cannot be negative");
        }
        this.currentCargo +=weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException{
        if( weight < 0){
            throw new InvalidOperationException("weight cannot be negative");
        }
        else if( weight > this.currentCargo){
            throw new InvalidOperationException("not enough cargo to unload");
        }
        this.currentCargo -= weight;
    }

    @Override
    public double getCargoCapacity(){
        return this.cargoCapacity;
    }

    @Override
    public double getCurrentCargo(){
        return this.currentCargo;
    }

    //methods from Maintainable Interface
    @Override
    public boolean needsMaintenance() {
        return ((this.getCurrentMileage() - this.getLastMileage()) >= 10000) || (this.maintenanceNeeded);
    }

    @Override
    public void scheduleMaintenance() {
        this.maintenanceNeeded = true;
    }

    @Override
    public void performMaintenance() {
        this.maintenanceNeeded = false; // set maintainance flag to false
        setLastMileage( getCurrentMileage()); // update last mileage
        System.out.println("maintenance performed for Bus " + getId());
    }
}
