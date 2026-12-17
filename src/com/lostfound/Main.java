package com.lostfound;

import com.lostfound.database.DatabaseConnection;
import com.lostfound.database.DatabaseInitializer;
import com.lostfound.view.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main Application Entry Point.
 * 
 * Smart Lost and Found Management System
 * Developed with Java, Java Swing, and MySQL (JDBC).
 */
public class Main {

    public static void main(String[] args) {
        // 1. Configure System Look and Feel for native crisp OS UI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set System Look and Feel: " + e.getMessage());
        }

        // 2. Initialize Database & Seed Starter Tables if needed
        System.out.println("=================================================");
        System.out.println("  Smart Lost and Found Management System");
        System.out.println("  Connecting to MySQL Database...");
        System.out.println("=================================================");

        boolean dbOk = DatabaseConnection.testConnection();
        if (dbOk) {
            System.out.println("✓ MySQL Database connected successfully!");
            DatabaseInitializer.initialize();
        } else {
            System.err.println("✗ Warning: Could not connect to MySQL database.");
            System.err.println("  Please check config.properties to ensure MySQL is running on localhost:3306.");
        }

        // 3. Launch Desktop Swing GUI on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);

                if (!dbOk) {
                    JOptionPane.showMessageDialog(frame,
                            "Warning: Could not connect to MySQL database at localhost:3306.\n\n"
                            + "Please ensure MySQL service is running and credentials in 'config.properties' match.\n"
                            + "Expected Database: lost_found_db",
                            "Database Warning",
                            JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                        "Fatal error launching GUI: " + ex.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

