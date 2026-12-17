package com.lostfound.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Abstract Base Class representing an Item in the Lost and Found system.
 * 
 * Demonstrates:
 * 1. Abstraction - Abstract class defining core item contract.
 * 2. Encapsulation - All member variables are private with validated getters/setters.
 * 3. Polymorphism - Subclasses LostItem and FoundItem override abstract display methods.
 */
public abstract class Item {
    // Encapsulation: Private member variables
    private int itemId;
    private int userId;
    private String userFullName;
    private String itemName;
    private String category;
    private String description;
    private String location;
    private Date itemDate;
    private String contactInfo;
    private String status;
    private Timestamp createdAt;

    // Default Constructor
    public Item() {
        this.status = "Reported";
    }

    // Parameterized Constructor
    public Item(int itemId, int userId, String itemName, String category, String description,
                String location, Date itemDate, String contactInfo, String status) {
        this.itemId = itemId;
        this.userId = userId;
        this.itemName = itemName;
        this.category = category;
        this.description = description;
        this.location = location;
        this.itemDate = itemDate;
        this.contactInfo = contactInfo;
        this.status = status;
    }

    // Constructor for creating new item prior to DB auto-increment ID
    public Item(int userId, String itemName, String category, String description,
                String location, Date itemDate, String contactInfo, String status) {
        this(0, userId, itemName, category, description, location, itemDate, contactInfo, status);
    }

    // ==========================================
    // Abstraction & Polymorphism: Abstract Methods
    // ==========================================

    /**
     * Returns whether this item is a Lost Item or Found Item.
     */
    public abstract String getItemType();

    /**
     * Returns a polymorphic formatted summary of item-specific metadata.
     */
    public abstract String getSummary();

    /**
     * Returns specific label for location (e.g., "Lost Location" vs "Found Location").
     */
    public abstract String getLocationLabel();

    /**
     * Returns specific label for date (e.g., "Date Lost" vs "Date Found").
     */
    public abstract String getDateLabel();

    // ==========================================
    // Encapsulation: Getters and Setters
    // ==========================================

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        if (itemId >= 0) {
            this.itemId = itemId;
        }
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        if (userId >= 0) {
            this.userId = userId;
        }
    }

    public String getUserFullName() {
        return userFullName != null ? userFullName : "User #" + userId;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        if (itemName != null && !itemName.trim().isEmpty()) {
            this.itemName = itemName.trim();
        }
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category != null) {
            this.category = category.trim();
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description != null) {
            this.description = description.trim();
        }
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        if (location != null) {
            this.location = location.trim();
        }
    }

    public Date getItemDate() {
        return itemDate;
    }

    public void setItemDate(Date itemDate) {
        this.itemDate = itemDate;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        if (contactInfo != null) {
            this.contactInfo = contactInfo.trim();
        }
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status != null && !status.trim().isEmpty()) {
            this.status = status.trim();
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
        return String.format("[%s #%d] %s (%s) - Status: %s", getItemType(), itemId, itemName, category, status);
    }
}

