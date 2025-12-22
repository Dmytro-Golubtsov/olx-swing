package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simple in-memory implementation of {@link AdRepository}.
 */

public class InMemoryAdRepository implements AdRepository {

    private final ConcurrentMap<Long, Ad> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0L);

    @Override
    public Ad save(Ad ad) {
        if (ad == null) {
            throw new IllegalArgumentException("ad must not be null");
        }

        Long id = ad.id();
        if (id == null) {
            id = idSequence.incrementAndGet();
        }

        // Preserve createdAt if already set, otherwise assign now
        LocalDateTime createdAt = ad.createdAt() != null ? ad.createdAt() : LocalDateTime.now();

        // Create a new instance with assigned id and createdAt
        Ad toStore = new Ad(
                id,
                ad.title(),
                ad.description(),
                ad.price(),
                ad.category(),
                ad.status(),
                ad.owner(),
                createdAt
        );

        storage.put(id, toStore);
        return toStore;
    }

    @Override
    public Optional<Ad> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Ad> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(Long id) {

    }

    @Override
    public List<Ad> findByOwner(User owner) {
        return List.of();
    }

    @Override
    public List<Ad> findActive() {
        return List.of();
    }

    @Override
    public List<Ad> searchActiveByText(String text) {
        return List.of();
    }
}
