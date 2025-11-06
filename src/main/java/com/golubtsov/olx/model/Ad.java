package com.golubtsov.olx.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Ad {

    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private Category category;
    private AdStatus status;
    private User owner;
    private LocalDateTime createdAt;

    public Ad() {
    }

    public Ad(Long id,
              String title,
              String description,
              BigDecimal price,
              Category category,
              AdStatus status,
              User owner,
              LocalDateTime createdAt) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.category = category;
        this.status = status;
        this.owner = owner;
        this.createdAt = createdAt;
    }

    public Ad(String title,
              String description,
              BigDecimal price,
              Category category,
              User owner) {

        this(null, title, description, price, category,
                AdStatus.ACTIVE, owner, null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public AdStatus getStatus() {
        return status;
    }

    public void setStatus(AdStatus status) {
        this.status = status;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ad ad)) return false;
        return id != null && Objects.equals(id, ad.id);
    }

    @Override
    public int hashCode() {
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
                ", owner=" + (owner != null ? owner.getEmail() : null) +
                ", createdAt=" + createdAt +
                '}';
    }
}
