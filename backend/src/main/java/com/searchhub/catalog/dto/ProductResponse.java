package com.searchhub.catalog.dto;

import com.searchhub.catalog.model.Category;

public record ProductResponse(
        String id,
        String name,
        Category category,
        int priceCents
) {}
