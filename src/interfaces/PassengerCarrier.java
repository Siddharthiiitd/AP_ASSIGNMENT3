package interfaces;
import exceptions.InvalidOperationException;
import exceptions.OverloadException;

public interface PassengerCarrier{
    void boardPassengers(int count) throws OverloadException, InvalidOperationException;
    void disembarkPassengers(int count) throws InvalidOperationException;
    int getCurrentPassengers(); // returns current passengers
    int getPassengerCapacity(); //returns max capacity
}