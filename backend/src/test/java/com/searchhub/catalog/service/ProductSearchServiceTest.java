package com.searchhub.catalog.service;

import com.searchhub.catalog.dto.ProductResponse;
import com.searchhub.catalog.dto.SearchResponse;
import com.searchhub.catalog.repository.ProductRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductSearchServiceTest {

    private final ProductSearchService service = new ProductSearchService(new ProductRepository());

    @Test
    void a3_trimsLowercasesAndExcludesInactiveProducts() {
        SearchResponse response = service.search("  ALPHA  ", "TOOLS", 0, 20);
        assertThat(response.items())
                .extracting(ProductResponse::id)
                .containsExactly("FIX-001", "FIX-002", "FIX-003");
        assertThat(response.total()).isEqualTo(3);
    }

    @Test
    void a4_treatsRegexCharactersAsLiterals() {
        SearchResponse plusMatch = service.search("A+B", "", 0, 20);
        assertThat(plusMatch.items())
                .extracting(ProductResponse::id)
                .containsExactly("FIX-005");

        SearchResponse dotStar = service.search(".*", "", 0, 20);
        assertThat(dotStar.items()).isEmpty();
        assertThat(dotStar.total()).isZero();
        assertThat(dotStar.totalPages()).isZero();
    }

    @Test
    void a5_filtersByExactCategoryAndRejectsUnknownCategory() {
        SearchResponse office = service.search("alpha", "OFFICE", 0, 20);
        assertThat(office.items())
                .extracting(ProductResponse::id)
                .containsExactly("FIX-007");

        assertThatThrownBy(() -> service.search("", "TO", 0, 20))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.search("", "tools", 0, 20))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void a6_paginatesDeterministicallyAndHandlesOutOfRangePages() {
        SearchResponse p0 = service.search("alpha", "TOOLS", 0, 2);
        assertThat(p0.items()).extracting(ProductResponse::id).containsExactly("FIX-001", "FIX-002");
        assertThat(p0.total()).isEqualTo(3);
        assertThat(p0.totalPages()).isEqualTo(2);

        SearchResponse p1 = service.search("alpha", "TOOLS", 1, 2);
        assertThat(p1.items()).extracting(ProductResponse::id).containsExactly("FIX-003");

        SearchResponse p2 = service.search("alpha", "TOOLS", 2, 2);
        assertThat(p2.items()).isEmpty();
        assertThat(p2.total()).isEqualTo(3);
        assertThat(p2.totalPages()).isEqualTo(2);
    }

    @Test
    void a7_rejectsOutOfBoundsInputs() {
        assertThatThrownBy(() -> service.search("", "", -1, 20)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.search("", "", 1001, 20)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.search("", "", 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.search("", "", 0, 101)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.search("a".repeat(81), "", 0, 20)).isInstanceOf(IllegalArgumentException.class);
    }
}
