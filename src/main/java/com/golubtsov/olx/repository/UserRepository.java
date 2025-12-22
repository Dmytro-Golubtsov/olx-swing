package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for users.
 * Can be implemented in memory, with a database, etc.
 */
public interface UserRepository {

    /**
     * Saves the given user.
     * If user.id() is null, a new id should be assigned.
     * If user.id() is not null, the existing user should be updated.
     */
    User save(User user);

    /**
     * Finds a user by id.
     */
    Optional<User> findById(Long id);

    /**
     * Finds a user by email (case-insensitive).
     */
    Optional<User> findByEmail(String email);

    /**
     * Returns all users (for debugging/testing).
     */
    List<User> findAll();

    /**
     * Deletes a user with the given id if it exists.
     */
    void deleteById(Long id);   // <-- добавили
}
