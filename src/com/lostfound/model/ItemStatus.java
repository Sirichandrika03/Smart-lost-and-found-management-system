package com.lostfound.model;

/**
 * Enum representing standard item status in the Lost and Found system.
 * Demonstrates type-safe constants.
 */
public enum ItemStatus {
    LOST("Lost"),
    FOUND("Found"),
    MATCHED("Matched"),
    RETURNED("Returned"),
    CANCELLED("Cancelled");

    private final String displayName;

    ItemStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static ItemStatus fromString(String text) {
        if (text == null) return LOST;
        for (ItemStatus s : ItemStatus.values()) {
            if (s.displayName.equalsIgnoreCase(text.trim()) || s.name().equalsIgnoreCase(text.trim())) {
                return s;
            }
        }
        return LOST;
    }
}

