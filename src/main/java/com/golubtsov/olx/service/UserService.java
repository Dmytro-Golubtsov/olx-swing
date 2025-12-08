package com.golubtsov.olx.service;

import com.golubtsov.olx.model.User;
import com.golubtsov.olx.repository.UserRepository;
import com.golubtsov.olx.util.PasswordUtils;
import com.golubtsov.olx.util.ValidationUtils;
import lombok.RequiredArgsConstructor;

import java.util.Locale;
import java.util.Optional;

/**
 * Application service for working with users.
 * <p>
 * Responsibilities:
 *  - registering new users
 *  - logging in users (email + password)
 *  - updating user profile data
 *  - changing user password
 *
 * Works with immutable {@link User} record – any change
 * creates a new instance and saves it via repository.
 */
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Registers a new user using a raw password (which will be hashed).
     *
     * @throws IllegalArgumentException if data is invalid or email is already used
     */
    public User register(String name,
                         String email,
                         String phone,
                         String rawPassword) {

        String trimmedName = safeTrim(name);
        String trimmedPhone = safeTrim(phone);
        String normalizedEmail = normalizeEmail(email);
        String normalizedPassword = safeTrim(rawPassword);

        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("Name must not be empty.");
        }

        // Regex-based validation
        ValidationUtils.requireValidEmail(normalizedEmail);
        if (!trimmedPhone.isEmpty()) {
            ValidationUtils.requireValidPhone(trimmedPhone);
        }
        ValidationUtils.requireValidPassword(normalizedPassword);

        // Check for duplicate email
        userRepository.findByEmail(normalizedEmail).ifPresent(existing -> {
            throw new IllegalArgumentException("User with this email already exists.");
        });

        String passwordHash = PasswordUtils.hashPassword(normalizedPassword);

        // Immutable record: create new instance, id will be assigned by repository
        User toSave = new User(
                null,
                trimmedName,
                normalizedEmail,
                trimmedPhone,
                passwordHash
        );

        return userRepository.save(toSave);
    }

    /**
     * Attempts to log in a user by email and password.
     *
     * @return Optional with user if credentials are valid, empty otherwise
     */
    public Optional<User> login(String email, String rawPassword) {
        String normalizedEmail = normalizeEmail(email);
        String normalizedPassword = safeTrim(rawPassword);

        if (normalizedEmail.isEmpty() || normalizedPassword.isEmpty()) {
            return Optional.empty();
        }

        Optional<User> userOpt = userRepository.findByEmail(normalizedEmail);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        boolean passwordOk = PasswordUtils.matches(normalizedPassword, user.passwordHash());

        if (!passwordOk) {
            return Optional.empty();
        }

        return Optional.of(user);
    }

    /**
     * Updates user data (name / email / phone).
     * <p>
     * Any parameter that is null or blank means "do not change this field".
     *
     * @throws IllegalArgumentException if user not found or new data is invalid
     *                                  (for example, email already used by another user)
     */
    public User updateUserData(Long userId,
                               String newName,
                               String newEmail,
                               String newPhone) {

        User current = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        String name = isBlank(newName) ? current.name() : newName.trim();
        String phone = isBlank(newPhone) ? current.phone() : newPhone.trim();

        String email;
        if (isBlank(newEmail)) {
            email = current.email();
        } else {
            email = normalizeEmail(newEmail);
            ValidationUtils.requireValidEmail(email);

            // Ensure the new email is not taken by another user
            userRepository.findByEmail(email).ifPresent(other -> {
                if (!other.id().equals(current.id())) {
                    throw new IllegalArgumentException("Another user with this email already exists.");
                }
            });
        }

        if (!isBlank(phone)) {
            ValidationUtils.requireValidPhone(phone);
        }

        if (name.isEmpty()) {
            throw new IllegalArgumentException("Name must not be empty.");
        }

        User updated = new User(
                current.id(),
                name,
                email,
                phone,
                current.passwordHash()
        );

        return userRepository.save(updated);
    }

    /**
     * Changes user's password (with old password verification).
     *
     * @throws IllegalArgumentException if user not found, old password is wrong
     *                                  or new password is invalid
     */
    public User changePassword(Long userId,
                               String oldPassword,
                               String newPassword) {

        User current = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (!PasswordUtils.matches(safeTrim(oldPassword), current.passwordHash())) {
            throw new IllegalArgumentException("Old password is incorrect.");
        }

        String newPass = safeTrim(newPassword);
        ValidationUtils.requireValidPassword(newPass);

        String newHash = PasswordUtils.hashPassword(newPass);

        User updated = new User(
                current.id(),
                current.name(),
                current.email(),
                current.phone(),
                newHash
        );

        return userRepository.save(updated);
    }

    // ==================== helpers ====================

    private String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String normalizeEmail(String email) {
        return safeTrim(email).toLowerCase(Locale.ROOT);
    }
}
