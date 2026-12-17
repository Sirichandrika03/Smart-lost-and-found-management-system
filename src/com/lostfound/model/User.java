package com.lostfound.model;

import java.sql.Timestamp;

/**
 * Abstract Base Class representing a User in the system.
 * 
 * Demonstrates:
 * 1. Abstraction - Abstract class defining blueprint for system actors with abstract methods.
 * 2. Encapsulation - Private fields with validated public getters and setters.
 * 3. Polymorphism - Subclasses override abstract methods for role-specific behaviors.
 */
public abstract class User {
    // Encapsulation: Private member variables
    private int userId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private String role;
    private Timestamp createdAt;

    // Default Constructor
    public User() {
    }

    // Parameterized Constructor
    public User(int userId, String username, String password, String fullName, String email, String phone, String role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    // Constructor for registration / new users without ID yet
    public User(String username, String password, String fullName, String email, String phone, String role) {
        this(0, username, password, fullName, email, phone, role);
    }

    // ==========================================
    // Abstraction & Polymorphism: Abstract Methods
    // ==========================================

    /**
     * Abstract method implemented by subclasses to provide custom badge.
     */
    public abstract String getRoleBadge();

    /**
     * Abstract method determining if user has full administrative privileges.
     */
    public abstract boolean hasAdminPrivileges();

    // ==========================================
    // Encapsulation: Getters and Setters
    // ==========================================

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        if (userId >= 0) {
            this.userId = userId;
        }
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username != null && !username.trim().isEmpty()) {
            this.username = username.trim();
        }
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password != null && !password.trim().isEmpty()) {
            this.password = password;
        }
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName != null && !fullName.trim().isEmpty()) {
            this.fullName = fullName.trim();
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email != null && email.contains("@")) {
            this.email = email.trim();
        }
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone != null) {
            this.phone = phone.trim();
        }
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        if (role != null) {
            this.role = role.trim().toUpperCase();
        }
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s", fullName, username, getRoleBadge());
    }
}

