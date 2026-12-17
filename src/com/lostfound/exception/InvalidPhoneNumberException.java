package com.lostfound.exception;

/**
 * Custom Exception thrown when an entered phone number does not conform
 * to standard phone formats (e.g. less than 10 digits or invalid characters).
 * 
 * Demonstrates:
 * 1. Exception Handling - Validates contact details to prevent corrupt data entry.
 */
public class InvalidPhoneNumberException extends ValidationException {

    private final String phoneInput;

    public InvalidPhoneNumberException(String phoneInput) {
        super("Phone Number", "Invalid phone number: '" + phoneInput + "'. "
                + "A valid phone number must contain at least 10 digits (e.g., 9876543210 or +1-555-0199).");
        this.phoneInput = phoneInput;
    }

    public InvalidPhoneNumberException(String phoneInput, String customMessage) {
        super("Phone Number", customMessage);
        this.phoneInput = phoneInput;
    }

    public String getPhoneInput() {
        return phoneInput;
    }
}
