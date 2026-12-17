package com.lostfound.exception;

/**
 * Base custom exception for all user input and validation errors.
 * Demonstrates Java Exception Hierarchy and Custom Checked Exceptions.
 */
public class ValidationException extends Exception {

    private final String fieldName;

    public ValidationException(String message) {
        super(message);
        this.fieldName = "General";
    }

    public ValidationException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
