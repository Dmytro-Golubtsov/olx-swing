package com.golubtsov.olx.util;

import lombok.experimental.UtilityClass;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Simple utility class for hashing and verifying passwords.
 * <p>
 * For real production systems you should use a stronger algorithm such as
 * bcrypt, scrypt or Argon2, preferably via a dedicated security library.
 * For this educational project, SHA-256 is sufficient.
 */
@UtilityClass
public class PasswordUtils {

    /**
     * Hashes the given raw (plain-text) password using SHA-256 and returns
     * the result as a hexadecimal string.
     *
     * @param rawPassword plain-text password, must not be null
     * @return hex-encoded SHA-256 hash of the password
     * @throws IllegalArgumentException if rawPassword is null
     * @throws IllegalStateException    if SHA-256 algorithm is not available
     */
    public String hashPassword(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("rawPassword must not be null");
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b)); // byte -> 2-digit hex
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifies that the given raw password matches the stored hash.
     *
     * @param rawPassword plain-text password provided by the user
     * @param passwordHash previously stored hash (hex-encoded SHA-256)
     * @return true if the hash of rawPassword equals passwordHash, false otherwise
     */
    public boolean matches(String rawPassword, String passwordHash) {
        if (rawPassword == null || passwordHash == null) {
            return false;
        }
        String calculated = hashPassword(rawPassword);
        // Use case-insensitive comparison in case the stored hash differs in letter case
        return calculated.equalsIgnoreCase(passwordHash);
    }
}
