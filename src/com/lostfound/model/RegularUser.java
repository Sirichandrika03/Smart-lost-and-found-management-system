package com.lostfound.model;

/**
 * RegularUser Class representing a student/faculty/standard user.
 * 
 * Demonstrates:
 * 1. Inheritance - Extends base class User.
 * 2. Polymorphism - Overrides getRoleBadge() and hasAdminPrivileges().
 * 3. Encapsulation - User-specific private fields with public getters/setters.
 */
public class RegularUser extends User {
    private String membershipType;
    private int reportedLostCount;
    private int reportedFoundCount;

    // Default Constructor
    public RegularUser() {
        super();
        setRole("USER");
        this.membershipType = "Campus Member";
    }

    // Parameterized Constructor
    public RegularUser(int userId, String username, String password, String fullName, String email, String phone) {
        super(userId, username, password, fullName, email, phone, "USER");
        this.membershipType = "Campus Member";
    }

    // Parameterized Constructor with membership type
    public RegularUser(int userId, String username, String password, String fullName, String email, String phone, String membershipType) {
        super(userId, username, password, fullName, email, phone, "USER");
        this.membershipType = membershipType;
    }

    // ==========================================
    // Polymorphic Method Implementations
    // ==========================================

    @Override
    public String getRoleBadge() {
        return "STANDARD USER (" + membershipType + ")";
    }

    @Override
    public boolean hasAdminPrivileges() {
        return false;
    }

    // ==========================================
    // User-Specific Getters and Setters
    // ==========================================

    public String getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(String membershipType) {
        if (membershipType != null && !membershipType.trim().isEmpty()) {
            this.membershipType = membershipType.trim();
        }
    }

    public int getReportedLostCount() {
        return reportedLostCount;
    }

    public void setReportedLostCount(int reportedLostCount) {
        this.reportedLostCount = Math.max(0, reportedLostCount);
    }

    public int getReportedFoundCount() {
        return reportedFoundCount;
    }

    public void setReportedFoundCount(int reportedFoundCount) {
        this.reportedFoundCount = Math.max(0, reportedFoundCount);
    }

    @Override
    public String toString() {
        return "[User] " + super.toString() + " - Type: " + membershipType;
    }
}

