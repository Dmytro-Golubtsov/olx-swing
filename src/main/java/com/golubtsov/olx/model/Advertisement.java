package com.golubtsov.olx.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


public class Advertisement {

    private String title;           // AD name
    private String description;     // AD description
    private Category category;      // AD category
    private BigDecimal price;       // price
    private Condition condition;    // condition


    private final Instant createdAt;
    private Instant updatedAt;

    public Advertisement(String title,
                         String description,
                         Category category,
                         BigDecimal price,
                         Condition condition) {
        this.title = Objects.requireNonNull(title);
        this.description = Objects.requireNonNull(description);
        this.category = Objects.requireNonNull(category);
        this.price = Objects.requireNonNull(price);
        this.condition = Objects.requireNonNull(condition);
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }


    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();

        if (title == null || title.isBlank()) {
            errors.put("title", "Add title.");
        } else if (title.length() > 120) {
            errors.put("title", "Title too long (120 symbols max.)");
        }

        if (description == null || description.isBlank()) {
            errors.put("description", "Add description.");
        }

        if (category == null) {
            errors.put("category", "Choose category.");
        }

        if (price == null) {
            errors.put("price", "Select price.");
        } else if (price.signum() < 0) {
            errors.put("price", "Price can't be negative.");
        }

        if (condition == null) {
            errors.put("condition", "Condition can't be null.");
        }

        return errors;
    }


    public void touch() {
        this.updatedAt = Instant.now();
    }

    //get-set methods

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; touch(); }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; touch(); }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; touch(); }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; touch(); }

    public Condition getCondition() { return condition; }
    public void setCondition(Condition condition) { this.condition = condition; touch(); }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
