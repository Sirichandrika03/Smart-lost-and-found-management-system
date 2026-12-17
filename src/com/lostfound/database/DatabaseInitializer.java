package com.lostfound.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseInitializer ensures that the database schema and starter data
 * exist before the Swing GUI starts.
 */
public class DatabaseInitializer {

    public static void initialize() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();

            // 1. Create Users Table
            String sqlUsers = "CREATE TABLE IF NOT EXISTS users ("
                    + "user_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "username VARCHAR(50) NOT NULL UNIQUE, "
                    + "password VARCHAR(100) NOT NULL, "
                    + "full_name VARCHAR(100) NOT NULL, "
                    + "email VARCHAR(100) NOT NULL, "
                    + "phone VARCHAR(20) NOT NULL, "
                    + "role ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                    + ")";
            stmt.executeUpdate(sqlUsers);

            // 2. Create Lost Items Table
            String sqlLost = "CREATE TABLE IF NOT EXISTS lost_items ("
                    + "lost_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "user_id INT NOT NULL, "
                    + "item_name VARCHAR(100) NOT NULL, "
                    + "category VARCHAR(50) NOT NULL, "
                    + "description TEXT NOT NULL, "
                    + "lost_location VARCHAR(150) NOT NULL, "
                    + "lost_date DATE NOT NULL, "
                    + "contact_info VARCHAR(100) NOT NULL, "
                    + "reward VARCHAR(50) DEFAULT 'None', "
                    + "status VARCHAR(20) NOT NULL DEFAULT 'Lost', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "CONSTRAINT fk_lost_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE"
                    + ")";
            stmt.executeUpdate(sqlLost);

            // 3. Create Found Items Table
            String sqlFound = "CREATE TABLE IF NOT EXISTS found_items ("
                    + "found_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "user_id INT NOT NULL, "
                    + "item_name VARCHAR(100) NOT NULL, "
                    + "category VARCHAR(50) NOT NULL, "
                    + "description TEXT NOT NULL, "
                    + "found_location VARCHAR(150) NOT NULL, "
                    + "found_date DATE NOT NULL, "
                    + "contact_info VARCHAR(100) NOT NULL, "
                    + "storage_location VARCHAR(150) DEFAULT 'Campus Security Office', "
                    + "status VARCHAR(20) NOT NULL DEFAULT 'Found', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "CONSTRAINT fk_found_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE"
                    + ")";
            stmt.executeUpdate(sqlFound);

            // Seed default Admin if no users exist
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("Seeding default users and records into lost_found_db...");
                stmt.executeUpdate("INSERT INTO users (username, password, full_name, email, phone, role) VALUES "
                        + "('admin', 'admin123', 'System Administrator', 'admin@lostfound.edu', '+1-800-555-0199', 'ADMIN'), "
                        + "('john_doe', 'user123', 'John Doe', 'john.doe@lostfound.edu', '+1-555-0101', 'USER'), "
                        + "('alice_smith', 'user123', 'Alice Smith', 'alice.s@lostfound.edu', '+1-555-0102', 'USER'), "
                        + "('robert_brown', 'user123', 'Robert Brown', 'robert.b@lostfound.edu', '+1-555-0103', 'USER')");

                stmt.executeUpdate("INSERT INTO lost_items (user_id, item_name, category, description, lost_location, lost_date, contact_info, reward, status) VALUES "
                        + "(2, 'Dell XPS 15 Laptop', 'Electronics', 'Silver Dell XPS 15 laptop with blue Linux sticker', 'Central Library 2nd Floor', '2026-11-10', 'john.doe@lostfound.edu', '$50', 'Lost'), "
                        + "(3, 'Leather Wallet', 'Bags & Wallets', 'Dark brown leather wallet with university ID card', 'Student Dining Hall', '2026-11-12', 'alice.s@lostfound.edu', '$20', 'Lost'), "
                        + "(4, 'Apple AirPods Pro', 'Electronics', 'White AirPods Pro in black protective case', 'Science Block Room 304', '2026-11-13', 'robert.b@lostfound.edu', 'None', 'Lost'), "
                        + "(2, 'Calculus 3 Textbook', 'Books', 'Stewart Calculus 8th Edition highlighted chapters', 'Math Department Hallway', '2026-11-08', 'john.doe@lostfound.edu', 'None', 'Returned')");

                stmt.executeUpdate("INSERT INTO found_items (user_id, item_name, category, description, found_location, found_date, contact_info, storage_location, status) VALUES "
                        + "(3, 'Dell Laptop (Silver)', 'Electronics', 'Found silver Dell laptop on study desk', 'Central Library 2nd Floor', '2026-11-10', 'library@lostfound.edu', 'Library Front Desk Locker #4', 'Found'), "
                        + "(4, 'Brown Leather Bifold Wallet', 'Bags & Wallets', 'Brown wallet with student ID under table 12', 'Student Dining Hall', '2026-11-12', 'dining@lostfound.edu', 'Security Vault', 'Found'), "
                        + "(2, 'AirPods in Black Case', 'Electronics', 'Apple wireless earbuds inside black case', 'Science Block Room 304', '2026-11-13', 'security@lostfound.edu', 'Security Office Room 101', 'Found'), "
                        + "(4, 'Blue HydroFlask Water Bottle', 'Other', '32oz cobalt blue insulated bottle', 'Gymnasium Court 1', '2026-11-14', 'gym@lostfound.edu', 'Gym Reception', 'Found')");
            }
            rs.close();
            System.out.println("Database initialization completed successfully.");
        } catch (SQLException e) {
            System.err.println("DatabaseInitializer Warning: " + e.getMessage());
        } finally {
            DatabaseConnection.close(stmt, conn);
        }
    }
}

