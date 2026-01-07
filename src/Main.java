import javax.swing.SwingUtilities;
import simulation.FleetSimulatorGUI;

//this class initiates the entire Fleet Simulation by invoking the FleetSimulatorGUI class.

public class Main {
    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> {
            try {
                FleetSimulatorGUI gui = new FleetSimulatorGUI();
                gui.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error launching GUI: " + e.getMessage());
            }
        });
    }
}