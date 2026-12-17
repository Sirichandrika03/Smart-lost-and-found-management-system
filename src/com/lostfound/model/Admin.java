package com.lostfound.model;

/**
 * Admin Class representing a System Administrator.
 * 
 * Demonstrates:
 * 1. Inheritance - Extends base class User.
 * 2. Polymorphism - Overrides getRoleBadge() and hasAdminPrivileges().
 * 3. Encapsulation - Admin-specific private fields with public getters/setters.
 */
public class Admin extends User {
    private String adminDepartment;
    private boolean canManageUsers;
    private boolean canDeleteRecords;

    // Default Constructor
    public Admin() {
        super();
        setRole("ADMIN");
        this.adminDepartment = "Security & Facilities Management";
        this.canManageUsers = true;
        this.canDeleteRecords = true;
    }

    // Parameterized Constructor
    public Admin(int userId, String username, String password, String fullName, String email, String phone) {
        super(userId, username, password, fullName, email, phone, "ADMIN");
        this.adminDepartment = "Security & Facilities Management";
        this.canManageUsers = true;
        this.canDeleteRecords = true;
    }

    // Parameterized Constructor with custom department
    public Admin(int userId, String username, String password, String fullName, String email, String phone, String adminDepartment) {
        super(userId, username, password, fullName, email, phone, "ADMIN");
        this.adminDepartment = adminDepartment;
        this.canManageUsers = true;
        this.canDeleteRecords = true;
    }

    // ==========================================
    // Polymorphic Method Implementations
    // ==========================================

    @Override
    public String getRoleBadge() {
        return "ADMINISTRATOR (Full Access)";
    }

    @Override
    public boolean hasAdminPrivileges() {
        return true;
    }

    // ==========================================
    // Admin-Specific Getters and Setters
    // ==========================================

    public String getAdminDepartment() {
        return adminDepartment;
    }

    public void setAdminDepartment(String adminDepartment) {
        this.adminDepartment = adminDepartment;
    }

    public boolean isCanManageUsers() {
        return canManageUsers;
    }

    public void setCanManageUsers(boolean canManageUsers) {
        this.canManageUsers = canManageUsers;
    }

    public boolean isCanDeleteRecords() {
        return canDeleteRecords;
    }

    public void setCanDeleteRecords(boolean canDeleteRecords) {
        this.canDeleteRecords = canDeleteRecords;
    }

    @Override
    public String toString() {
        return "[Admin] " + super.toString() + " - Dept: " + adminDepartment;
    }
}

