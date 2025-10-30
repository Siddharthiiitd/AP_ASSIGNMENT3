package concrete;
import vehicles.WaterVehicle;
import interfaces.CargoCarrier;
import interfaces.Maintainable;
import interfaces.FuelConsumable;
import exceptions.InsufficientFuelException;
import exceptions.InvalidOperationException;
import exceptions.OverloadException;


public class CargoShip extends WaterVehicle implements CargoCarrier, Maintainable, FuelConsumable {
    private double fuelLevel;
    private double cargoCapacity;
    private double currentCargo;
    private boolean maintenanceNeeded;

    public CargoShip(String id, String model, double maxSpeed, boolean hasSail) {
        super(id, model, maxSpeed, hasSail);
        this.cargoCapacity = 50000.0; 
        this.currentCargo = 0.0;
        this.maintenanceNeeded = false;
        // Conditional initialization of fuel level
        if (!hasSail) {
            this.fuelLevel = 0.0;
        }
    }
    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) {
            throw new InvalidOperationException("Distance cannot be negative.");
        }
        
        if (!super.getHasSail()) { 
            double fuelConsumed = consumeFuel(distance);
            System.out.println("CargoShip, ID: " + getId() + " -> sailing and consuming " + fuelConsumed + " liters of fuel.");
        } 
        else {
            System.out.println("CargoShip, ID: " + getId() + " -> Sailing with cargo, using wind power."); //message for non-fuel
        }
        super.setCurrentMileage(getCurrentMileage() + distance);
    }

    @Override
    public double calculateFuelEfficiency() {
        if (super.getHasSail()) {
            return 0.0; // No fuel consumed
        } 
        else {
            return 4.0; // 4.0 km/l for fuel-powered ships
        }
    }
    
    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (super.getHasSail()) {
            throw new InvalidOperationException("This ship is sail-powered and cannot be refueled.");
        }
        if (amount <= 0) {
            throw new InvalidOperationException("Fuel amount must be positive."); //
        }
        this.fuelLevel += amount;
    }
    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        if (super.getHasSail()) {
            return 0.0; // No fuel consumed for sail-powered ships
        }
        double fuelNeeded = distance / calculateFuelEfficiency();
        if (fuelNeeded > this.fuelLevel) {
            throw new InsufficientFuelException("Not enough fuel to complete the journey.");
        }
        this.fuelLevel -= fuelNeeded;
        return fuelNeeded;
    }
    @Override
    public double getFuelLevel() {
        return this.fuelLevel;
    }

    // methods from cargoCarrier Interface
    @Override
    public void loadCargo(double weight) throws OverloadException{
        if( this.currentCargo + weight > this.cargoCapacity){
            throw new OverloadException("Airplane capacity exceeded");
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

    // methods from Maintainable interface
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
        System.out.println("maintenance performed for CargoShip " + getId());
    }
}
