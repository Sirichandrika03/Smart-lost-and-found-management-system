package com.lostfound.exception;

/**
 * Custom Exception thrown when a mandatory form input field is left empty or blank.
 * 
 * Demonstrates:
 * 1. Exception Handling - Custom subclass of ValidationException.
 * 2. Encapsulation - Tracks specific fieldName and provides descriptive message.
 */
public class EmptyFieldException extends ValidationException {

    public EmptyFieldException(String fieldName) {
        super(fieldName, "The field '" + fieldName + "' cannot be empty. Please provide a valid value.");
    }

    public EmptyFieldException(String fieldName, String customMessage) {
        super(fieldName, customMessage);
    }
}
