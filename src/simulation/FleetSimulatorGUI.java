package simulation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import vehicles.Vehicle;
import concrete.Car;
import concrete.Bus;
import concrete.Truck;
import interfaces.FuelConsumable;

/* 
 * this class handles all the ui applications. It creates three panels (top, center and bottom),
 * the top panel contains the shared resourse i.e the Total highway Distance,
 * the center panel consist of Vehicle table which contains all the info info abput the vehicles (id, model, mileage, fuel level, status)
 * the bottom panel consist of 4 buttons serving as the control panel for the entire simulation. They help in starting, stopping and refuelling.
 * 
 */

public class FleetSimulatorGUI extends JFrame {

    // --- GUI Components ---
    private JLabel lblTotalDistance;
    private JTable vehicleTable;
    private DefaultTableModel tableModel;
    private JButton btnStartUnsafe, btnStartSafe, btnStop, btnRefuel;

    // --- Simulation Data ---
    private Highway highway;
    private List<VehicleThread> vehicleThreads = new ArrayList<>();
    private List<Vehicle> vehicleList = new ArrayList<>();

    public FleetSimulatorGUI() {
        // 1. Setup the Main Window
        setTitle("Fleet Highway Simulator (Assignment 3)");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 2. Initialize Shared Resource
        highway = new Highway();

        // 3. Create the Top Panel (Highway Counter)
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(230, 240, 255)); // Pale Blue
        topPanel.setBorder(BorderFactory.createTitledBorder("Shared Resource"));
        
        lblTotalDistance = new JLabel("Total Highway Distance: 0 km");
        lblTotalDistance.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(lblTotalDistance);
        
        add(topPanel, BorderLayout.NORTH);

        // 4. Create the Center Panel (Vehicle Table)
        String[] columnNames = {"ID", "Model", "Max Speed", "Mileage", "Fuel", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0);
        vehicleTable = new JTable(tableModel);
        vehicleTable.setRowHeight(30);
        vehicleTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        add(new JScrollPane(vehicleTable), BorderLayout.CENTER);

        // 5. Create the Bottom Panel (Controls)
        JPanel bottomPanel = new JPanel();
        
        btnStartUnsafe = new JButton("Start Simulation (Unsafe)");
        btnStartSafe = new JButton("Start Simulation (Safe)");
        btnStop = new JButton("Stop Simulation");
        btnRefuel = new JButton("Refuel Selected");

        btnStartUnsafe.setBackground(new Color(255, 200, 200));  //red
        btnStartSafe.setBackground(new Color(200, 255, 200));   //green

        bottomPanel.add(btnStartUnsafe);
        bottomPanel.add(btnStartSafe);
        bottomPanel.add(btnStop);
        bottomPanel.add(btnRefuel);

        add(bottomPanel, BorderLayout.SOUTH);

        vehicleList.add(new Car("C001", "Honda Civic", 120, 4));
        vehicleList.add(new Bus("B001", "Volvo Bus", 80, 50));
        vehicleList.add(new Truck("T001", "Tata Truck", 100, 6));

        // Initialize the table rows
        for (Vehicle v : vehicleList) {
            // Initial fuel setup for display
            if(v instanceof FuelConsumable) {
                try { ((FuelConsumable)v).refuel(20); } catch(Exception e){}
            }
            
            Object[] rowData = {
                v.getId(), 
                v.getModel(), 
                v.getMaxSpeed(), 
                0.0, 
                (v instanceof FuelConsumable) ? ((FuelConsumable)v).getFuelLevel() : "N/A", 
                "Ready"
            };
            tableModel.addRow(rowData);
        }

        // 7. Add Action Listeners
        btnStartUnsafe.addActionListener(e -> startSimulation(false));
        btnStartSafe.addActionListener(e -> startSimulation(true));
        btnStop.addActionListener(e -> stopSimulation());
        btnRefuel.addActionListener(e -> refuelSelectedVehicle());
    }


    private void startSimulation(boolean useSafeMode) {
        stopSimulation(); 
        highway.reset();
        vehicleThreads.clear();
        lblTotalDistance.setText("Total Highway Distance: 0 km");

        for (int i = 0; i < vehicleList.size(); i++) {
            Vehicle v = vehicleList.get(i);
            
            // Reset vehicle stats for new run
            v.setCurrentMileage(0);
            
            // calculate how much to add to reach 50.
            if(v instanceof FuelConsumable) {
                try { 
                    double current = ((FuelConsumable)v).getFuelLevel();
                    double target = 20.0;
                    if(current < target) {
                        ((FuelConsumable)v).refuel(target - current); 
                    }
                } catch(Exception e){}
            }
            

            VehicleThread vt = new VehicleThread(v, highway, this, useSafeMode, i);
            vehicleThreads.add(vt);
            new Thread(vt).start();
        }
        
        btnStartUnsafe.setEnabled(false);
        btnStartSafe.setEnabled(false);
    }

    private void stopSimulation() {
        for (VehicleThread vt : vehicleThreads) {
            vt.stop();
        }
        vehicleThreads.clear();
        btnStartUnsafe.setEnabled(true);
        btnStartSafe.setEnabled(true);
    }

    private void refuelSelectedVehicle() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < vehicleThreads.size()) {
            VehicleThread vt = vehicleThreads.get(selectedRow);
            vt.refuelAndResume(50.0); // amount to refuel
            tableModel.setValueAt("Refueling...", selectedRow, 5);
        } else {
            JOptionPane.showMessageDialog(this, "Please select a running vehicle row to refuel.");
        }
    }

    public void updateVehicleRow(int rowIndex, double mileage, double fuel, String status) {
        SwingUtilities.invokeLater(() -> {
            tableModel.setValueAt(String.format("%.2f", mileage), rowIndex, 3);
            tableModel.setValueAt(String.format("%.2f", fuel), rowIndex, 4);
            tableModel.setValueAt(status, rowIndex, 5);
            lblTotalDistance.setText("Total Highway Distance: " + highway.getTotalDistance() + " km");
        });
    }
    /*
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FleetSimulatorGUI().setVisible(true);
        });
    }
    */
}