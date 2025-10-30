package vehicles;
import exceptions.InvalidOperationException;
import exceptions.InsufficientFuelException;
import exceptions.OverloadException;

public abstract class Vehicle implements Comparable<Vehicle> {
    private String id;
    private String model;
    private double maxSpeed;
    private double currentMileage;
    private double lastMileage;

    public Vehicle(String id, String model, double maxspeed){
        if( id == null || id.trim().isEmpty()){
            throw new IllegalArgumentException("ID cannot be empty");
        }
        this.id = id;
        this.model= model;
        this.maxSpeed = maxspeed;
        this.currentMileage = 0.0;
        this.lastMileage=0.0;
    }
    public abstract void move(double distance) throws InvalidOperationException , InsufficientFuelException, OverloadException;
    public abstract double calculateFuelEfficiency();
    public abstract double estimateJourneyTime(double distance);
    
    void displayInfo(){
        System.out.println("Vehicle ID: " + id);
        System.out.println("Vehicle model: " + model);
        System.out.println("Max Speed: " + maxSpeed);
        System.out.println("Current mileage: " + currentMileage);
    }

    public double getCurrentMileage(){
        return currentMileage;
    }
    public void setCurrentMileage(double currentMileage) {
        this.currentMileage = currentMileage;
    }

    public double getLastMileage(){
        return this.lastMileage;
    }

    public void setLastMileage(double value){
        this.lastMileage=value;
   }

    public String getId(){
        return id;
    }
    public String getModel(){
        return model;
    }

    public double getMaxSpeed(){
        return maxSpeed;
    }

    @Override   // method from comparable interface overidden here to make vehicle class comparable based on fuel efficiency
    public int compareTo(Vehicle other){
        return Double.compare(other.getMaxSpeed(),this.getMaxSpeed());
    }
}
