package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.AdStatus;
import com.golubtsov.olx.model.User;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class InMemoryAdRepository implements AdRepository {

    private final Map<Long, Ad> storage = new HashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0L);

    @Override
    public synchronized Ad save(Ad ad) {
        if (ad.getId() == null) {
            long newId = idSequence.incrementAndGet();
            ad.setId(newId);
        }
        storage.put(ad.getId(), ad);
        return ad;
    }

    @Override
    public Optional<Ad> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Ad> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Ad> findByOwner(User owner) {
        if (owner == null) {
            return List.of();
        }
        return storage.values().stream()
                .filter(ad -> ad.getOwner() != null
                        && Objects.equals(ad.getOwner().getId(), owner.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Ad> findByStatus(AdStatus status) {
        if (status == null) {
            return List.of();
        }
        return storage.values().stream()
                .filter(ad -> status.equals(ad.getStatus()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Ad> searchByText(String text) {
        if (text == null || text.isBlank()) {
            return findAll();
        }
        String lower = text.toLowerCase();
        return storage.values().stream()
                .filter(ad ->
                        (ad.getTitle() != null && ad.getTitle().toLowerCase().contains(lower)) ||
                                (ad.getDescription() != null && ad.getDescription().toLowerCase().contains(lower)))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}