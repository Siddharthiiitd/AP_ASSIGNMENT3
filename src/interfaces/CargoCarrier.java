package interfaces;
import exceptions.InvalidOperationException;
import exceptions.OverloadException;

public interface CargoCarrier {

    void loadCargo(double weight) throws OverloadException; // Loads
    void unloadCargo(double weight) throws InvalidOperationException; //Unloads
    double getCargoCapacity(); // return max capacity
    double getCurrentCargo(); // returns current cargo
}