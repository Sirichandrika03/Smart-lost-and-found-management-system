package com.lostfound.exception;

/**
 * Custom Exception thrown when a database CRUD operation encounters a failure.
 * Wraps low-level SQLExceptions to avoid leaking database internals.
 */
public class DatabaseOperationException extends Exception {

    public DatabaseOperationException(String operation, Throwable cause) {
        super("Database error during " + operation + ": " + (cause != null ? cause.getMessage() : "Unknown error"), cause);
    }

    public DatabaseOperationException(String message) {
        super(message);
    }
}
