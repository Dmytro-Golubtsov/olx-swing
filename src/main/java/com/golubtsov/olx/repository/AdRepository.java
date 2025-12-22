package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for advertisements.
 * Can be implemented in memory, with a database, text files, etc.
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
     * Returns all ads (for debugging/testing).
     */
    List<Ad> findAll();

    /**
     * Deletes an ad with the given id if it exists.
     */
    void deleteById(Long id);

    /**
     * Returns all ads owned by the given user.
     */
    List<Ad> findByOwner(User owner);

    /**
     * Returns all ads with status ACTIVE.
     */
    List<Ad> findActive();

    /**
     * Returns ACTIVE ads whose title or description contains the given text.
     */
    List<Ad> searchActiveByText(String text);
}
