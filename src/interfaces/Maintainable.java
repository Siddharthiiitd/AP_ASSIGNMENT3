package interfaces;

public interface Maintainable{
    void scheduleMaintenance(); // sets maintenance flag
    boolean needsMaintenance(); // True if mileage>10000km
    void performMaintenance(); // resets flag, prints message
}