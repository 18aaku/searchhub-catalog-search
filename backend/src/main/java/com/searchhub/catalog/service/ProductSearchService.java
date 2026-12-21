package com.searchhub.catalog.service;

import com.searchhub.catalog.dto.ProductResponse;
import com.searchhub.catalog.dto.SearchResponse;
import com.searchhub.catalog.model.Category;
import com.searchhub.catalog.model.Product;
import com.searchhub.catalog.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class ProductSearchService {

    public static final int MAX_QUERY_LENGTH = 80;
    public static final int MAX_PAGE = 1000;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 100;

    private final ProductRepository repository;

    public ProductSearchService(ProductRepository repository) {
        this.repository = repository;
    }

    public SearchResponse search(String rawQuery, String rawCategory, int page, int size) {
        String normalizedQuery = normalizeQuery(rawQuery);
        Category category = parseCategory(rawCategory);
        validatePagination(page, size);

        ProductRepository.SearchResult result = repository.findActive(normalizedQuery, category, page, size);
        int totalPages = result.total() == 0 ? 0 : (int) Math.ceil((double) result.total() / size);

        List<ProductResponse> items = result.items().stream()
                .map(ProductSearchService::toResponse)
                .toList();

        return new SearchResponse(items, page, size, result.total(), totalPages);
    }

    private String normalizeQuery(String rawQuery) {
        if (rawQuery == null) {
            return "";
        }
        String trimmed = rawQuery.trim().toLowerCase(Locale.ROOT);
        if (trimmed.length() > MAX_QUERY_LENGTH) {
            throw new IllegalArgumentException("q must be at most " + MAX_QUERY_LENGTH + " characters");
        }
        return trimmed;
    }

    private Category parseCategory(String rawCategory) {
        if (rawCategory == null) {
            return null;
        }
        String trimmed = rawCategory.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return Category.valueOf(trimmed);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("category must be one of TOOLS, OFFICE, ELECTRONICS");
        }
    }

    private void validatePagination(int page, int size) {
        if (page < 0 || page > MAX_PAGE) {
            throw new IllegalArgumentException("page must be between 0 and " + MAX_PAGE);
        }
        if (size < MIN_SIZE || size > MAX_SIZE) {
            throw new IllegalArgumentException("size must be between " + MIN_SIZE + " and " + MAX_SIZE);
        }
    }

    private static ProductResponse toResponse(Product p) {
        return new ProductResponse(p.id(), p.name(), p.category(), p.priceCents());
    }
}
