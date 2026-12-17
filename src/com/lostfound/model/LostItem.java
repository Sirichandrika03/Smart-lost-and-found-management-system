package com.lostfound.model;

import java.sql.Date;

/**
 * LostItem Class representing an item reported as lost by a user.
 * 
 * Demonstrates:
 * 1. Inheritance - Extends base class Item.
 * 2. Polymorphism - Overrides getItemType(), getSummary(), getLocationLabel(), getDateLabel().
 * 3. Encapsulation - Private field 'reward' with getter/setter.
 */
public class LostItem extends Item {
    private String reward;

    // Default Constructor
    public LostItem() {
        super();
        setStatus("Lost");
        this.reward = "None";
    }

    // Parameterized Constructor
    public LostItem(int lostId, int userId, String itemName, String category, String description,
                    String lostLocation, Date lostDate, String contactInfo, String reward, String status) {
        super(lostId, userId, itemName, category, description, lostLocation, lostDate, contactInfo, status);
        this.reward = (reward != null && !reward.trim().isEmpty()) ? reward.trim() : "None";
    }

    // Constructor for reporting new lost item
    public LostItem(int userId, String itemName, String category, String description,
                    String lostLocation, Date lostDate, String contactInfo, String reward) {
        this(0, userId, itemName, category, description, lostLocation, lostDate, contactInfo, reward, "Lost");
    }

    // ==========================================
    // Polymorphic Method Implementations
    // ==========================================

    @Override
    public String getItemType() {
        return "Lost Item";
    }

    @Override
    public String getSummary() {
        return String.format("Lost on %s at %s | Reward: %s", 
                getItemDate() != null ? getItemDate().toString() : "Unknown", 
                getLocation(), 
                reward);
    }

    @Override
    public String getLocationLabel() {
        return "Lost Location";
    }

    @Override
    public String getDateLabel() {
        return "Date Lost";
    }

    // ==========================================
    // Encapsulation: Specific Getter & Setter
    // ==========================================

    public String getReward() {
        return reward;
    }

    public void setReward(String reward) {
        this.reward = (reward != null && !reward.trim().isEmpty()) ? reward.trim() : "None";
    }

    @Override
    public String toString() {
        return "[LOST] " + getItemName() + " (" + getCategory() + ") - Lost at: " + getLocation();
    }
}

