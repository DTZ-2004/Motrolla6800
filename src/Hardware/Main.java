package Hardware;

import GUI.MainWindow;

import javax.swing.SwingUtilities;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zeriva
//
// Builds the computer and opens the GUI.
public class Main {
    public static void main(String[] args) {
        // Swing windows must be created on the Swing (event) thread
        SwingUtilities.invokeLater(() -> {
            Computer computer = new Computer();
            MainWindow window = new MainWindow(computer);
            window.setVisible(true);
        });
    }
}
