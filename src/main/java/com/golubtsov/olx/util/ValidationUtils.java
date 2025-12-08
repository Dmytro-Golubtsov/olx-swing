package com.golubtsov.olx.util;

import java.util.regex.Pattern;

/**
 * Utility class for validating user input with regular expressions.
 * Throws IllegalArgumentException when data is invalid.
 */
public final class ValidationUtils {

    // Email pattern: local-part@domain
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // Phone number: optional '+' at the beginning and 9–15 digits
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+?[0-9]{9,15}$"
    );

    // Password: at least 8 characters
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^.{8,}$"
    );

    private ValidationUtils() {
        // utility class, no instances
    }

    /**
     * Validates email and throws IllegalArgumentException when invalid.
     */
    public static void requireValidEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be empty.");
        }
        String trimmed = email.trim();
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Email format is invalid.");
        }
    }

    /**
     * Validates phone number and throws IllegalArgumentException when invalid.
     * Phone is optional – caller decides whether empty value is allowed.
     */
    public static void requireValidPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number must not be empty.");
        }
        String normalized = phone.trim().replaceAll("[\\s-()]", "");
        if (!PHONE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                    "Phone number is invalid. Use digits and optional '+' (9–15 digits)."
            );
        }
    }

    /**
     * Validates password and throws IllegalArgumentException when invalid.
     * Currently requires minimum length of 8 characters.
     */
    public static void requireValidPassword(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Password must not be null.");
        }
        String value = rawPassword.trim();
        if (!PASSWORD_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        }
    }
}
