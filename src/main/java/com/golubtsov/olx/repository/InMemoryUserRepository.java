package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simple in-memory implementation of {@link UserRepository}.
 * <p>
 * Not thread-safe for concurrent modifications in a real multi-threaded environment,
 * but perfectly fine for a simple console/Swing application.
 */
public class InMemoryUserRepository implements UserRepository {

    private final ConcurrentMap<Long, User> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0L);

    @Override
    public User save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }

        Long id = user.id();
        if (id == null) {
            id = idSequence.incrementAndGet();
        }

        // Create a new instance with assigned id to keep immutability
        User toStore = new User(
                id,
                user.name(),
                user.email(),
                user.phone(),
                user.passwordHash()
        );

        storage.put(id, toStore);
        return toStore;
    }

    @Override
    public Optional<User> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        return storage.values().stream()
                .filter(u -> u.email() != null
                        && u.email().toLowerCase(Locale.ROOT).equals(normalized))
                .findFirst();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(Long id) {

    }
}
