package com.searchhub.catalog.model;

public record Product(
        String id,
        String name,
        String nameKey,
        Category category,
        int priceCents,
        boolean active
) {}
