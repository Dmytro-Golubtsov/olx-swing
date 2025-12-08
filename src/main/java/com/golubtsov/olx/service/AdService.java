package com.golubtsov.olx.service;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.AdStatus;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.User;
import com.golubtsov.olx.repository.AdRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Application service for working with advertisements.
 * <p>
 * Responsibilities:
 *  - creating new ads
 *  - listing and searching ads
 *  - editing existing ads
 *  - deleting (soft-deleting) ads
 *
 * Works with immutable {@link Ad} record – any change
 * creates a new instance and saves it via repository.
 */
@RequiredArgsConstructor
public class AdService {

    private final AdRepository adRepository;

    /**
     * Creates a new ad for the given owner.
     * The ad is initially ACTIVE and gets current time as createdAt.
     *
     * @throws IllegalArgumentException if input data is invalid
     */
    public Ad createAd(User owner,
                       String title,
                       String description,
                       BigDecimal price,
                       Category category) {

        if (owner == null) {
            throw new IllegalArgumentException("Owner must not be null.");
        }

        String trimmedTitle = safeTrim(title);
        String trimmedDescription = safeTrim(description);

        if (trimmedTitle.isEmpty()) {
            throw new IllegalArgumentException("Title must not be empty.");
        }
        if (price == null) {
            throw new IllegalArgumentException("Price must not be null.");
        }
        if (price.signum() < 0) {
            throw new IllegalArgumentException("Price must not be negative.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category must not be null.");
        }

        Ad toSave = new Ad(
                null,                    // id will be assigned by the repository
                trimmedTitle,
                trimmedDescription,
                price,
                category,
                AdStatus.ACTIVE,
                owner,
                LocalDateTime.now()
        );

        return adRepository.save(toSave);
    }

    /**
     * Returns all ACTIVE ads ordered by createdAt (newest first).
     */
    public List<Ad> listActiveAds() {
        return adRepository.findAll().stream()
                .filter(ad -> ad.status() == AdStatus.ACTIVE)
                .sorted(byCreatedAtDesc())
                .toList();
    }

    /**
     * Returns all ads created by the given owner (any status),
     * ordered by createdAt (newest first).
     */
    public List<Ad> listAdsByOwner(User owner) {
        if (owner == null) {
            return List.of();
        }

        return adRepository.findAll().stream()
                .filter(ad -> ad.owner() != null && Objects.equals(ad.owner().id(), owner.id()))
                .sorted(byCreatedAtDesc())
                .toList();
    }

    /**
     * Searches ACTIVE ads by text in title or description (case-insensitive).
     */
    public List<Ad> searchActiveAds(String query) {
        String q = safeTrim(query).toLowerCase(Locale.ROOT);

        return adRepository.findAll().stream()
                .filter(ad -> ad.status() == AdStatus.ACTIVE)
                .filter(ad -> matchesQuery(ad, q))
                .sorted(byCreatedAtDesc())
                .toList();
    }

    /**
     * Finds ad by its id.
     */
    public Optional<Ad> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return adRepository.findById(id);
    }

    /**
     * Edits an existing ad.
     * <p>
     * Only the owner of the ad is allowed to edit it.
     * Any parameter that is null (or blank for Strings) means "do not change".
     *
     * @throws IllegalArgumentException if ad not found, user not allowed
     *                                  or updated data is invalid
     */
    public Ad updateAd(Long adId,
                       User currentUser,
                       String newTitle,
                       String newDescription,
                       BigDecimal newPrice,
                       Category newCategory) {

        if (adId == null) {
            throw new IllegalArgumentException("Ad id must not be null.");
        }
        if (currentUser == null) {
            throw new IllegalArgumentException("Current user must not be null.");
        }

        Ad current = adRepository.findById(adId)
                .orElseThrow(() -> new IllegalArgumentException("Ad not found: " + adId));

        ensureOwner(current, currentUser);

        String title = isBlank(newTitle) ? current.title() : newTitle.trim();
        String description = isBlank(newDescription) ? current.description() : newDescription.trim();
        BigDecimal price = newPrice != null ? newPrice : current.price();
        Category category = newCategory != null ? newCategory : current.category();

        if (title.isEmpty()) {
            throw new IllegalArgumentException("Title must not be empty.");
        }
        if (price == null) {
            throw new IllegalArgumentException("Price must not be null.");
        }
        if (price.signum() < 0) {
            throw new IllegalArgumentException("Price must not be negative.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category must not be null.");
        }

        Ad updated = new Ad(
                current.id(),
                title,
                description,
                price,
                category,
                current.status(),
                current.owner(),
                current.createdAt()
        );

        return adRepository.save(updated);
    }

    /**
     * Soft-delete an ad: mark it as DELETED.
     * <p>
     * Only the owner of the ad is allowed to delete it.
     *
     * @throws IllegalArgumentException if ad not found or user not allowed
     */
    public Ad deleteAd(Long adId, User currentUser) {
        if (adId == null) {
            throw new IllegalArgumentException("Ad id must not be null.");
        }
        if (currentUser == null) {
            throw new IllegalArgumentException("Current user must not be null.");
        }

        Ad current = adRepository.findById(adId)
                .orElseThrow(() -> new IllegalArgumentException("Ad not found: " + adId));

        ensureOwner(current, currentUser);

        if (current.status() == AdStatus.DELETED) {
            return current;
        }

        Ad deleted = new Ad(
                current.id(),
                current.title(),
                current.description(),
                current.price(),
                current.category(),
                AdStatus.DELETED,
                current.owner(),
                current.createdAt()
        );

        return adRepository.save(deleted);
    }

    // ==================== helpers ====================

    private String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private Comparator<Ad> byCreatedAtDesc() {
        return Comparator.comparing(
                        (Ad ad) -> ad.createdAt(),
                        Comparator.nullsLast(Comparator.naturalOrder())
                )
                .reversed();
    }

    private boolean matchesQuery(Ad ad, String query) {
        if (query.isEmpty()) {
            return true; // empty query -> all active ads
        }
        String title = ad.title() != null ? ad.title().toLowerCase(Locale.ROOT) : "";
        String desc = ad.description() != null ? ad.description().toLowerCase(Locale.ROOT) : "";
        return title.contains(query) || desc.contains(query);
    }

    private void ensureOwner(Ad ad, User user) {
        if (ad.owner() == null || ad.owner().id() == null || user.id() == null) {
            throw new IllegalArgumentException("Owner information is missing.");
        }
        if (!Objects.equals(ad.owner().id(), user.id())) {
            throw new IllegalArgumentException("Only the owner can modify this ad.");
        }
    }
}
