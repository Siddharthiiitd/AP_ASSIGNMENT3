package simulation;

import vehicles.Vehicle;
import interfaces.FuelConsumable;

/**
 * VehicleThread is a Runnable that simulates one vehicle moving on the highway.
 * Each vehicle runs in its own thread and updates: its's own individual mileage, shared Highway distance, GUI table row assigned.
 *
 * If the vehicle runs out of fuel, the thread pauses itself and waits until 
 * it is refueled. Once fuel is added, the thread resumes and continues moving.
 *
 * main tasks
 *   1. Repeatedly move the vehicle for each simulation step
 *   2. Convert and accumulate double distances into whole km for Highway
 *   3. Check fuel level and pause when empty
 *   4. Update GUI from a worker thread using SwingUtilities.invokeLater()
 *
 * This class uses multi-threading concepts such as:
 *   - Shared resource access
 *   - Synchronization control
 *   - Thread pausing/resuming using wait() and notify()
 */

public class VehicleThread implements Runnable {
    private Vehicle vehicle;
    private Highway highway;
    private FleetSimulatorGUI gui;
    private boolean useSafeMode;
    private int rowIndex; // Which row in the table corresponds to this thread
    private volatile boolean running = true;
    private boolean paused = false;

    private double partialDistance = 0.0;

    public VehicleThread(Vehicle v, Highway h, FleetSimulatorGUI gui, boolean safe, int row) {
        this.vehicle = v;
        this.highway = h;
        this.gui = gui;
        this.useSafeMode = safe;
        this.rowIndex = row;
    }

    @Override
    public void run() {
        while (running) {
            synchronized (this) {
                while (paused) {
                    try {
                        gui.updateVehicleRow(rowIndex, vehicle.getCurrentMileage(), getFuel(), "Out of Fuel (Paused)");
                        wait();
                    } catch (InterruptedException e) {
                    }
                }
            }

            try {
                // 1. Calculate distance for this time step (approx 100ms)
                // Speed (km/h) / 3600 = km/s. Multiplied by 10 for simulation speed.
                double dist = vehicle.getMaxSpeed() / 3600.0 * 10;

                // 2. Update Vehicle (Handles doubles fine)
                vehicle.move(dist);

                // 3. Accumulate distance for the Shared Counter (Needs Int)
                partialDistance += dist;

                if (partialDistance >= 1.0) {
                    int increment = (int) partialDistance; // Get the whole number part (e.g., 1 or 2)
                    partialDistance -= increment; // Keep the remaining fraction (e.g., 0.3) for next time

                    // Update Shared Resource with the whole number (ensure that we don't lose the
                    // fraction part)
                    if (useSafeMode) {
                        highway.addDistanceSafe(increment);
                    } else {
                        highway.addDistanceUnsafe(increment);
                    }
                }

                // 4. Fuel Check
                double fuel = getFuel();

                //5. GUI UPDATE
                if (fuel <= 0.0001 ) {
                    // mark as paused and immediately show correct status
                    paused = true;
                    gui.updateVehicleRow(rowIndex, vehicle.getCurrentMileage(), fuel, "Out of Fuel (Paused)");
                    continue; // go to top of while(running), next loop will hit the paused/wait block
                }

                // only if we still have fuel, show "Running"
                gui.updateVehicleRow(rowIndex, vehicle.getCurrentMileage(), fuel, "Running");

                Thread.sleep(100); // Update every 100ms
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public synchronized void refuelAndResume(double amount) {
        if (vehicle instanceof FuelConsumable) {
            try {
                ((FuelConsumable) vehicle).refuel(amount);
            } catch (Exception e) {
            }
            this.paused = false;
            notify();
        }
    }

    private double getFuel() {
        if( vehicle instanceof FuelConsumable){
            double f = ((FuelConsumable)vehicle).getFuelLevel();
            if(f < 0.0001) { return 0.0;}
            return f;
        }
        return 0.0;
    }

    public void stop() {
        running = false;
    }
}