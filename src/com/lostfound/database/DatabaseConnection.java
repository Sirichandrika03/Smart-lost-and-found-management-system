package com.lostfound.database;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * DatabaseConnection handles JDBC connection management for MySQL.
 * 
 * Features:
 * - Reads external config.properties or classpath resources
 * - Implements automated fallback for credentials
 * - Provides safe connection closing and health test utility
 */
public class DatabaseConnection {

    private static String host = "localhost";
    private static int port = 3306;
    private static String dbName = "lost_found_db";
    private static String user = "root";
    private static String password = "Siri-25r11a62e6";
    private static String altUser = "pbl_user";
    private static String altPassword = "PblNewPass_2026!";

    static {
        loadConfiguration();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Warning: MySQL JDBC Driver class not found in standard classpath: " + e.getMessage());
        }
    }

    private static void loadConfiguration() {
        Properties props = new Properties();
        File configFile = new File("config.properties");
        try {
            if (configFile.exists()) {
                try (InputStream fis = new FileInputStream(configFile)) {
                    props.load(fis);
                }
            } else {
                InputStream is = DatabaseConnection.class.getResourceAsStream("/config.properties");
                if (is != null) {
                    props.load(is);
                }
            }

            if (!props.isEmpty()) {
                host = props.getProperty("db.host", host);
                port = Integer.parseInt(props.getProperty("db.port", String.valueOf(port)));
                dbName = props.getProperty("db.name", dbName);
                user = props.getProperty("db.user", user);
                password = props.getProperty("db.password", password);
                altUser = props.getProperty("db.alt.user", altUser);
                altPassword = props.getProperty("db.alt.password", altPassword);
            }
        } catch (Exception e) {
            System.err.println("Note: Using default database connection properties (" + e.getMessage() + ")");
        }
    }

    /**
     * Establishes and returns an active JDBC Connection to MySQL.
     * Uses SSL disabled and allowPublicKeyRetrieval=true for local compatibility.
     */
    public static Connection getConnection() throws SQLException {
        String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true",
                host, port, dbName);

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException primaryEx) {
            // Attempt alternate user credentials if primary fails
            if (altUser != null && !altUser.isEmpty()) {
                try {
                    return DriverManager.getConnection(url, altUser, altPassword);
                } catch (SQLException altEx) {
                    throw new SQLException("Database Connection Failed (tried both " + user + " and " + altUser + "): " 
                            + primaryEx.getMessage(), primaryEx);
                }
            }
            throw primaryEx;
        }
    }

    /**
     * Returns true if connection to MySQL server and database succeeds.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("testConnection check failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Utility method to safely close JDBC resources without boilerplate try-catch.
     */
    public static void close(AutoCloseable... closeables) {
        for (AutoCloseable c : closeables) {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    // Getters for configuration metadata
    public static String getDbUrl() {
        return String.format("jdbc:mysql://%s:%d/%s", host, port, dbName);
    }

    public static String getDbName() {
        return dbName;
    }

    public static String getUser() {
        return user;
    }
}

