package com.lostfound.exception;

/**
 * Custom Exception thrown when an Item ID is invalid (non-numeric, negative, zero,
 * or referencing a non-existent item in the database).
 * 
 * Demonstrates:
 * 1. Exception Handling - Captures invalid ID and displays formatted error.
 */
public class InvalidItemIdException extends ValidationException {

    private final String invalidValue;

    public InvalidItemIdException(String invalidValue) {
        super("Item ID", "Invalid Item ID: '" + invalidValue + "'. Item ID must be a positive integer.");
        this.invalidValue = invalidValue;
    }

    public InvalidItemIdException(int itemId, String customMessage) {
        super("Item ID", customMessage);
        this.invalidValue = String.valueOf(itemId);
    }

    public InvalidItemIdException(String invalidValue, String customMessage) {
        super("Item ID", customMessage);
        this.invalidValue = invalidValue;
    }

    public String getInvalidValue() {
        return invalidValue;
    }
}
