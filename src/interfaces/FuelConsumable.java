package interfaces;
import exceptions.InvalidOperationException;
import exceptions.InsufficientFuelException;

public interface FuelConsumable {
    void refuel(double amount) throws InvalidOperationException;
    double getFuelLevel(); //returns current fuel level
    double consumeFuel(double distance) throws InsufficientFuelException; // reduces fuel based on efficiency and return consumed amount
}



