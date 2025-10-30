package concrete;

import vehicles.LandVehicle;
import interfaces.FuelConsumable;
import interfaces.Maintainable;
import interfaces.PassengerCarrier;
import exceptions.InvalidOperationException;
import exceptions.InsufficientFuelException;
import exceptions.OverloadException;

public class Car extends LandVehicle implements FuelConsumable, Maintainable, PassengerCarrier {
    private double fuelLevel;
    private int passengerCapacity;
    private int currentPassengers;
    private boolean maintenanceNeeded;

    public Car(String id, String model, double maxSpeed, int numWheels) {
        super(id, model, maxSpeed, numWheels);
        this.fuelLevel = 0.0;
        this.passengerCapacity = 5;
        this.currentPassengers = 0;
        this.maintenanceNeeded = false;
    }

    @Override // method from Vehicle class
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) {
            throw new InvalidOperationException(" Distance cannot be negative.");
        }

        try {
            double fuelConsumed = consumeFuel(distance);
            System.out.println( "Car, ID: " + getId() + " -> Driving on road, consuming " + fuelConsumed + " liters of fuel.");
            super.setCurrentMileage(getCurrentMileage() + distance); //update mileage
        } catch (InsufficientFuelException e) {
            System.out.println("Move failed: " + e.getMessage());
            throw e;
        }
    }

    public double calculateFuelEfficiency() {
        return 15.0;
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

    // methods from PassengerCarrier Interface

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

    // methods from maintainable interface

    @Override
    public boolean needsMaintenance() {
        return ((this.getCurrentMileage() - this.getLastMileage()) >= 10000) || (this.maintenanceNeeded);
    }

    @Override
    public void scheduleMaintenance() {
        this.maintenanceNeeded = false;
    }

    @Override
    public void performMaintenance() {
        this.maintenanceNeeded = false; // set maintainance flag to false
        setLastMileage( getCurrentMileage()); // update last mileage
        System.out.println("maintenance performed for car " + getId());
    }

}
