package com.searchhub.catalog.controller;

import com.searchhub.catalog.repository.ProductRepository;
import com.searchhub.catalog.service.ProductSearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductSearchController.class)
@Import({ProductSearchService.class, ProductRepository.class})
class ProductSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsSpecCompliantPayload() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value("FIX-001"))
                .andExpect(jsonPath("$.items[0].priceCents").value(10000))
                .andExpect(jsonPath("$.items[0].active").doesNotExist())
                .andExpect(jsonPath("$.items[0].nameKey").doesNotExist())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void returns400OnNonNumericSize() throws Exception {
        mockMvc.perform(get("/api/products/search").param("size", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void returns400OnInvalidCategory() throws Exception {
        mockMvc.perform(get("/api/products/search").param("category", "TO"))
                .andExpect(status().isBadRequest());
    }
}
