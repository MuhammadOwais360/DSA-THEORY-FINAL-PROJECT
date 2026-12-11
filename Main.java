import javax.swing.SwingUtilities;  // import Swing helper to start the GUI safely

/*
 * MAIN CLASS - the program starts here.
 *
 * Compile:  javac *.java
 * Run:      java Main
 */
public class Main {  // main class of the project
    public static void main(String[] args) {  // program execution starts here
        System.setProperty("awt.useSystemAAFontSettings", "on");  // smooth text using system font settings
        System.setProperty("swing.aatext", "true");  // enable anti-aliasing for Swing text

        // load saved data from airport_data.txt, or create sample flights
        if (!AirportLogic.loadData()) AirportLogic.seedData();  // load saved data; if it fails, create sample data

        // open the window
        SwingUtilities.invokeLater(() -> new AirportSimulatorGUI().setVisible(true));  // create and show the window on the Swing UI thread
    }
}
