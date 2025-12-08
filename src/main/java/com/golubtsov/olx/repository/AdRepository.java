package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.Ad;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for advertisements.
 */
public interface AdRepository {

    /**
     * Saves the given ad.
     * If ad.id() is null, a new id should be assigned.
     * If ad.id() is not null, the existing ad should be updated.
     */
    Ad save(Ad ad);

    /**
     * Finds an ad by id.
     */
    Optional<Ad> findById(Long id);

    /**
     * Returns all ads.
     */
    List<Ad> findAll();
}
