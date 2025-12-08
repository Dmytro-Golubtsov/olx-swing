package com.golubtsov.olx.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain model representing an advertisement in the OLX-like application.
 * <p>
 * An {@code Ad} is owned by a {@link User} and has:
 *  - title and description
 *  - price and category
 *  - status (e.g. ACTIVE, ARCHIVED, DELETED)
 *  - creation timestamp
 *  - numeric identifier assigned by the repository
 *
 * Implemented as an immutable record.
 */
public record Ad(
        Long id,
        String title,
        String description,
        BigDecimal price,
        Category category,
        AdStatus status,
        User owner,
        LocalDateTime createdAt
) {

    /**
     * Convenience constructor used when creating a new ad in code,
     * before it is saved by the repository.
     * <p>
     * The id and createdAt fields are expected to be set later
     * (e.g. in the service layer).
     */
    public Ad(String title,
              String description,
              BigDecimal price,
              Category category,
              User owner) {

        this(null, title, description, price, category,
                AdStatus.ACTIVE, owner, null);
    }

    // ---------- equals / hashCode / toString ----------

    /**
     * Equality is based solely on {@code id}, assuming that ids are unique.
     * If {@code id} is null, two ads are never considered equal.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ad ad)) return false;
        return id != null && Objects.equals(id, ad.id);
    }

    @Override
    public int hashCode() {
        // Keep consistent with equals: use id-based hash or 0 if id is null.
        return id != null ? Objects.hash(id) : 0;
    }

    @Override
    public String toString() {
        return "Ad{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", price=" + price +
                ", category=" + category +
                ", status=" + status +
                ", owner=" + (owner != null ? owner.email() : null) +
                ", createdAt=" + createdAt +
                '}';
    }
}
