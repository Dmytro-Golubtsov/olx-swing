package com.golubtsov.olx.model;

import java.util.Objects;

/**
 * Domain model representing an application user.
 * <p>
 * In this project a user has:
 *  - basic profile information (name, email, phone)
 *  - a hashed password (no plain-text passwords stored)
 *  - a generated numeric identifier
 *
 * This is implemented as an immutable record. All fields are final.
 */
public record User(
        Long id,
        String name,
        String email,
        String phone,
        /**
         * Stores the hash of the user's password, not the plain text.
         * <p>
         * For example, SHA-256, bcrypt, etc. In this project we use SHA-256
         * via {@code PasswordUtils}, but the model does not depend on
         * a specific hashing algorithm.
         */
        String passwordHash
) {

    /**
     * Legacy constructor without password. Kept for backwards compatibility.
     * Prefer using constructors that accept {@code passwordHash}.
     */
    public User(Long id, String name, String email, String phone) {
        this(id, name, email, phone, null);
    }

    /**
     * Legacy constructor without password hash.
     * Prefer using {@link #User(String, String, String, String)} instead.
     */
    public User(String name, String email, String phone) {
        this(null, name, email, phone, null);
    }

    /**
     * Constructor for creating a new user before it is persisted.
     * The {@code id} is typically assigned by the repository.
     */
    public User(String name, String email, String phone, String passwordHash) {
        this(null, name, email, phone, passwordHash);
    }

    // ---------- equals / hashCode / toString ----------

    /**
     * Equality is based on:
     *  - {@code id}, if both users have a non-null id
     *  - otherwise, on {@code email}
     *
     * Passwords and other fields are intentionally not part of the equality.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        if (id != null && user.id != null) {
            return Objects.equals(id, user.id);
        }
        return Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        // Keep hashCode consistent with equals: use id if available, otherwise email.
        return id != null ? Objects.hash(id) : Objects.hash(email);
    }

    @Override
    public String toString() {
        // Intentionally do not include passwordHash
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }
}
