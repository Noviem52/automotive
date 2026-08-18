package automotive;

// OOP CONCEPT: PACKAGE
// This class belongs to the automotive package, which organizes the project source code.

import automotive.ui.LoginFrame;
import automotive.util.FileHandler;
import automotive.util.DataCache;
import automotive.util.UITheme;
import javax.swing.*;

/**
 * Main class - entry point for the Automotive Service Center Management System.
 * 
 * 
 * Default login credentials (created automatically on first run):
 *   Username: admin
 *   Password: Admin@123!
 *   Role    : Manager
 * In this assignment we have our log in credentials:
 * Username: thoon(Thoon Eain Si-TP088189)
 *   Password: Thoon123!@
 *   Role    : Manager
 * 
 *   Username: lin(Lin Khant-TP085964)
 *   Password: Lin123!@
 *   Role    : Technician
 * 
 *   Username: thu(Thu Thu San-TP097128)
 *   Password: Thu123!@
 *   Role    : Counter Staff
 * 
 *   Username: sai(Sai Myo Lin Naing-TP088607)
 *   Password: Sai123!@
 *   Role    : Customer
 *
 *   Username: nov(test account)
 *   Password: Noviem123!
 *   Role    : Customer
 */


public class Main {

    // Only one main() method is used as the single entry point of the whole system.
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException ignored) {
        }
        UITheme.applyGlobalFontSizes();

        try {
            FileHandler.initializeDataDirectory();
            DataCache.initAll();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Unable to load program data: " + e.getMessage(),
                "Startup Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                // OOP CONCEPT: CLASS AND OBJECT
                // LoginFrame is a class, and loginFrame is an object created from that class.
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Unable to start the program: " + e.getMessage(),
                    "Program Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
