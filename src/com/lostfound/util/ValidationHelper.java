package com.lostfound.util;

import com.lostfound.exception.EmptyFieldException;
import com.lostfound.exception.InvalidItemIdException;
import com.lostfound.exception.InvalidPhoneNumberException;
import com.lostfound.exception.ValidationException;
import java.sql.Date;
import java.util.regex.Pattern;

/**
 * ValidationHelper provides centralized validation routines that throw
 * specific, strongly-typed custom exceptions.
 * 
 * Demonstrates:
 * 1. Exception Handling - Throws EmptyFieldException, InvalidItemIdException,
 *    and InvalidPhoneNumberException.
 * 2. Regular Expressions & Data Verification.
 */
public class ValidationHelper {

    // Regex allowing international format, parentheses, dashes, spaces, and min 10 digits
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9\\s\\-\\(\\)]{10,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /**
     * Validates that a string field is not null and not empty after trimming.
     * @throws EmptyFieldException if value is null or empty
     */
    public static String validateNotEmpty(String value, String fieldName) throws EmptyFieldException {
        if (value == null || value.trim().isEmpty()) {
            throw new EmptyFieldException(fieldName);
        }
        return value.trim();
    }

    /**
     * Validates that a phone number contains valid characters and at least 10 digits.
     * @throws InvalidPhoneNumberException if phone format or length is invalid
     * @throws EmptyFieldException if phone is null or empty
     */
    public static String validatePhoneNumber(String phone) throws EmptyFieldException, InvalidPhoneNumberException {
        validateNotEmpty(phone, "Phone Number");
        String trimmed = phone.trim();

        // Extract only digits to verify minimum length
        String digitsOnly = trimmed.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 10) {
            throw new InvalidPhoneNumberException(trimmed, 
                    "Phone number '" + trimmed + "' has only " + digitsOnly.length() 
                    + " digits. A valid phone number must contain at least 10 numeric digits.");
        }

        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidPhoneNumberException(trimmed);
        }

        return trimmed;
    }

    /**
     * Validates that a contact info string (phone and/or email) contains a valid phone or email.
     * @throws EmptyFieldException if contact is empty
     * @throws InvalidPhoneNumberException if contact appears to be a phone number but is invalid
     */
    public static String validateContactInfo(String contact) throws EmptyFieldException, InvalidPhoneNumberException {
        validateNotEmpty(contact, "Contact Information");
        String trimmed = contact.trim();

        // If it looks primarily like a phone number (contains digits and dashes/plus, no @)
        if (!trimmed.contains("@")) {
            String digitsOnly = trimmed.replaceAll("[^0-9]", "");
            if (digitsOnly.length() < 10) {
                throw new InvalidPhoneNumberException(trimmed,
                        "Contact phone number '" + trimmed + "' must contain at least 10 digits (found " 
                        + digitsOnly.length() + ").");
            }
        }
        return trimmed;
    }

    /**
     * Parses and validates an item ID from user input string.
     * @throws EmptyFieldException if idStr is empty
     * @throws InvalidItemIdException if idStr is non-numeric or <= 0
     */
    public static int validateItemId(String idStr) throws EmptyFieldException, InvalidItemIdException {
        validateNotEmpty(idStr, "Item ID");
        try {
            int id = Integer.parseInt(idStr.trim());
            if (id <= 0) {
                throw new InvalidItemIdException(idStr, "Item ID must be a positive integer greater than zero.");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new InvalidItemIdException(idStr);
        }
    }

    /**
     * Validates a date string in YYYY-MM-DD format and returns a java.sql.Date.
     * @throws EmptyFieldException if dateStr is empty
     * @throws ValidationException if format is invalid
     */
    public static Date validateDate(String dateStr, String fieldName) throws EmptyFieldException, ValidationException {
        validateNotEmpty(dateStr, fieldName);
        try {
            return Date.valueOf(dateStr.trim());
        } catch (IllegalArgumentException e) {
            throw new ValidationException(fieldName, 
                    "Invalid date format for '" + fieldName + "': '" + dateStr + "'. Expected format: YYYY-MM-DD (e.g. 2026-11-18).");
        }
    }

    /**
     * Validates an email address syntax.
     * @throws EmptyFieldException if email is empty
     * @throws ValidationException if syntax is invalid
     */
    public static String validateEmail(String email) throws EmptyFieldException, ValidationException {
        validateNotEmpty(email, "Email Address");
        String trimmed = email.trim();
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Email Address", "Invalid email format: '" + trimmed + "'. Expected format: user@domain.com");
        }
        return trimmed;
    }
}
