package com.lostfound.controller;

import com.lostfound.database.DatabaseConnection;
import com.lostfound.model.Admin;
import com.lostfound.model.RegularUser;
import com.lostfound.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * UserController handles user data persistence and authentication.
 * 
 * Demonstrates:
 * 1. Abstraction - Implements the UserOperations interface.
 * 2. Polymorphism - Returns Admin or RegularUser polymorphically as a base User reference.
 * 3. Encapsulation - Queries the database and packages fields into encapsulated objects.
 */
public class UserController implements UserOperations {

    @Override
    public User authenticate(String username, String password) {
        if (username == null || password == null) return null;

        String sql = "SELECT * FROM users WHERE BINARY username = ? AND password = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username.trim());
            ps.setString(2, password.trim());
            rs = ps.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            System.err.println("Authentication Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, ps, conn);
        }
        return null;
    }

    @Override
    public boolean registerUser(User user) {
        if (user == null || isUsernameTaken(user.getUsername())) {
            return false;
        }

        String sql = "INSERT INTO users (username, password, full_name, email, phone, role) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet generatedKeys = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getRole() != null ? user.getRole().toUpperCase() : "USER");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    user.setUserId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("User Registration Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(generatedKeys, ps, conn);
        }
        return false;
    }

    @Override
    public boolean isUsernameTaken(String username) {
        if (username == null || username.trim().isEmpty()) return true;

        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username.trim());
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Check Username Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, ps, conn);
        }
        return false;
    }

    @Override
    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            System.err.println("Get User By ID Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, ps, conn);
        }
        return null;
    }

    @Override
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY user_id ASC";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Get All Users Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, stmt, conn);
        }
        return list;
    }

    @Override
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete User Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(ps, conn);
        }
        return false;
    }

    @Override
    public int getUserCount() {
        String sql = "SELECT COUNT(*) FROM users";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("User Count Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, stmt, conn);
        }
        return 0;
    }

    /**
     * Polymorphic Factory Helper:
     * Maps database row to either an Admin or a RegularUser instance based on the role column.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String username = rs.getString("username");
        String pass = rs.getString("password");
        String fullName = rs.getString("full_name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String role = rs.getString("role");

        User user;
        if ("ADMIN".equalsIgnoreCase(role)) {
            user = new Admin(id, username, pass, fullName, email, phone);
        } else {
            user = new RegularUser(id, username, pass, fullName, email, phone);
        }
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}

