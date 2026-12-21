package com.searchhub.catalog.repository;

import com.searchhub.catalog.model.Category;
import com.searchhub.catalog.model.Product;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Repository
public class ProductRepository {

    private final List<Product> products;

    public ProductRepository() {
        List<Product> seed = new ArrayList<>(50_007);
        seed.add(fixture("FIX-001", "Alpha Drill", Category.TOOLS, 10000, true));
        seed.add(fixture("FIX-002", "Alpha Drill", Category.TOOLS, 12000, true));
        seed.add(fixture("FIX-003", "Alpha Driver", Category.TOOLS, 9000, true));
        seed.add(fixture("FIX-004", "Alpha Hidden", Category.TOOLS, 5000, false));
        seed.add(fixture("FIX-005", "A+B Adapter", Category.ELECTRONICS, 7000, true));
        seed.add(fixture("FIX-006", "AB Adapter", Category.ELECTRONICS, 6000, true));
        seed.add(fixture("FIX-007", "Alpha Notebook", Category.OFFICE, 1300, true));

        Category[] categories = Category.values();
        for (int j = 0; j < 50_000; j++) {
            String serial = String.format("%06d", j);
            seed.add(fixture(
                    "P" + serial,
                    "Item " + serial,
                    categories[j % 3],
                    499 + (j % 500) * 25,
                    j % 17 != 0
            ));
        }

        this.products = List.copyOf(seed);
    }

    public SearchResult findActive(String normalizedPrefix, Category category, int page, int size) {
        List<Product> matching = products.stream()
                .filter(Product::active)
                .filter(p -> normalizedPrefix.isEmpty() || p.nameKey().startsWith(normalizedPrefix))
                .filter(p -> category == null || p.category() == category)
                .sorted(Comparator.comparing(Product::nameKey).thenComparing(Product::id))
                .toList();

        long total = matching.size();
        int fromIndex = page * size;
        List<Product> pageItems = fromIndex >= matching.size()
                ? List.of()
                : matching.subList(fromIndex, Math.min(fromIndex + size, matching.size()));

        return new SearchResult(pageItems, total);
    }

    private static Product fixture(String id, String name, Category category, int priceCents, boolean active) {
        return new Product(id, name, name.trim().toLowerCase(Locale.ROOT), category, priceCents, active);
    }

    public record SearchResult(List<Product> items, long total) {}
}