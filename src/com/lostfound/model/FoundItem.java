package com.lostfound.model;

import java.sql.Date;

/**
 * FoundItem Class representing an item discovered and turned in.
 * 
 * Demonstrates:
 * 1. Inheritance - Extends base class Item.
 * 2. Polymorphism - Overrides getItemType(), getSummary(), getLocationLabel(), getDateLabel().
 * 3. Encapsulation - Private field 'storageLocation' with getter/setter.
 */
public class FoundItem extends Item {
    private String storageLocation;

    // Default Constructor
    public FoundItem() {
        super();
        setStatus("Found");
        this.storageLocation = "Campus Security Office";
    }

    // Parameterized Constructor
    public FoundItem(int foundId, int userId, String itemName, String category, String description,
                     String foundLocation, Date foundDate, String contactInfo, String storageLocation, String status) {
        super(foundId, userId, itemName, category, description, foundLocation, foundDate, contactInfo, status);
        this.storageLocation = (storageLocation != null && !storageLocation.trim().isEmpty()) 
                ? storageLocation.trim() : "Campus Security Office";
    }

    // Constructor for reporting new found item
    public FoundItem(int userId, String itemName, String category, String description,
                     String foundLocation, Date foundDate, String contactInfo, String storageLocation) {
        this(0, userId, itemName, category, description, foundLocation, foundDate, contactInfo, storageLocation, "Found");
    }

    // ==========================================
    // Polymorphic Method Implementations
    // ==========================================

    @Override
    public String getItemType() {
        return "Found Item";
    }

    @Override
    public String getSummary() {
        return String.format("Found on %s at %s | Stored at: %s", 
                getItemDate() != null ? getItemDate().toString() : "Unknown", 
                getLocation(), 
                storageLocation);
    }

    @Override
    public String getLocationLabel() {
        return "Found Location";
    }

    @Override
    public String getDateLabel() {
        return "Date Found";
    }

    // ==========================================
    // Encapsulation: Specific Getter & Setter
    // ==========================================

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = (storageLocation != null && !storageLocation.trim().isEmpty()) 
                ? storageLocation.trim() : "Campus Security Office";
    }

    @Override
    public String toString() {
        return "[FOUND] " + getItemName() + " (" + getCategory() + ") - Stored at: " + storageLocation;
    }
}

