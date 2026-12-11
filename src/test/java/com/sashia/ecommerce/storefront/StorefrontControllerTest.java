package com.sashia.ecommerce.storefront;

import com.sashia.shared.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Storefront Controller Tests")
class StorefrontControllerTest extends BaseControllerTest {

    private static final String BASE_URL = "/storefront";

    @Nested
    @DisplayName("GET " + BASE_URL + "/products")
    class ReadProducts {

        @Test
        @DisplayName("Should return public product summaries without admin audit fields")
        void shouldReturnPublicProducts() throws Exception {
            mockMvc().perform(get(BASE_URL + "/products")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.page.totalElements", greaterThanOrEqualTo(4)))
                    .andExpect(jsonPath("$.content[0].id").isNumber())
                    .andExpect(jsonPath("$.content[0].title").isString())
                    .andExpect(jsonPath("$.content[0].createdAt").doesNotExist())
                    .andExpect(jsonPath("$.content[0].updatedAt").doesNotExist());
        }

        @Test
        @DisplayName("Should filter public products by name")
        void shouldFilterProductsByName() throws Exception {
            mockMvc().perform(get(BASE_URL + "/products")
                            .param("name", "iphone")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].title").value("Apple iPhone 16 Pro"));
        }
    }

    @Nested
    @DisplayName("GET " + BASE_URL + "/products/{id}")
    class ReadProductDetail {

        @Test
        @DisplayName("Should return 404 when product does not exist")
        void shouldReturnNotFound() throws Exception {
            mockMvc().perform(get(BASE_URL + "/products/{id}", 0L)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET " + BASE_URL + "/categories")
    class ReadCategories {

        @Test
        @DisplayName("Should return lean categories without audit timestamps")
        void shouldReturnLeanCategories() throws Exception {
            mockMvc().perform(get(BASE_URL + "/categories")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(3))
                    .andExpect(jsonPath("$[0].id").isNumber())
                    .andExpect(jsonPath("$[0].name").isString())
                    .andExpect(jsonPath("$[0].createdAt").doesNotExist())
                    .andExpect(jsonPath("$[0].updatedAt").doesNotExist());
        }
    }

    @Nested
    @DisplayName("GET " + BASE_URL + "/filters")
    class ReadFilters {

        @Test
        @DisplayName("Should return lean categories, filterable attributes, and tags")
        void shouldReturnLeanFilters() throws Exception {
            mockMvc().perform(get(BASE_URL + "/filters")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.categories").isArray())
                    .andExpect(jsonPath("$.attributes").isArray())
                    .andExpect(jsonPath("$.tags").isArray())
                    .andExpect(jsonPath("$.tags[0].createdAt").doesNotExist())
                    .andExpect(jsonPath("$.attributes[0].createdAt").doesNotExist())
                    .andExpect(jsonPath("$.attributes[0].isFilterable").doesNotExist());
        }
    }

    @Nested
    @DisplayName("GET " + BASE_URL + "/delivery-methods")
    class ReadDeliveryMethods {

        @Test
        @DisplayName("Should return public delivery methods")
        void shouldReturnDeliveryMethods() throws Exception {
            mockMvc().perform(get(BASE_URL + "/delivery-methods")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }
    }

}
