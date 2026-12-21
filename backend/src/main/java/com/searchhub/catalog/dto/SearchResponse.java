package com.searchhub.catalog.dto;

import java.util.List;

public record SearchResponse(
        List<ProductResponse> items,
        int page,
        int size,
        long total,
        int totalPages
) {}
