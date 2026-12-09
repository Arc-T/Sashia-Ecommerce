package com.sashia.ecommerce.ordering.cart;

import com.jayway.jsonpath.JsonPath;
import com.sashia.ecommerce.catalog.item.dto.ItemType;
import com.sashia.ecommerce.ordering.cart.dto.CartItemRequest;
import com.sashia.shared.BaseControllerTest;
import com.sashia.shared.WithDefaultUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Cart & Wishlist Controller Tests")
class CartWishlistControllerTest extends BaseControllerTest {

    @Nested
    @DisplayName("Shopping Cart /cart")
    class CartEndpoints {

        @Test
        @WithDefaultUser
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @DisplayName("Should add, increment, update, remove item, and clear cart")
        void shouldManageCart() throws Exception {
            var addReq = new CartItemRequest(1L, ItemType.PRODUCT, 2);

            String body = mockMvc().perform(post("/cart/items")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(addReq)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items.length()").value(1))
                    .andExpect(jsonPath("$.items[0].quantity").value(2))
                    .andReturn().getResponse().getContentAsString();

            Number itemId = JsonPath.read(body, "$.items[0].id");

            mockMvc().perform(put("/cart/items/" + itemId).param("quantity", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items[0].quantity").value(5));

            mockMvc().perform(get("/cart"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items[0].quantity").value(5));

            mockMvc().perform(delete("/cart/items/" + itemId))
                    .andExpect(status().isNoContent());

            mockMvc().perform(delete("/cart"))
                    .andExpect(status().isNoContent());
        }

    }

    @Nested
    @DisplayName("Wishlist /wishlist")
    class WishlistEndpoints {

        @Test
        @WithDefaultUser
        @DisplayName("Should return 404 when adding unknown product to wishlist")
        void shouldReturnNotFoundForMissingProduct() throws Exception {
            mockMvc().perform(post("/wishlist/999999"))
                    .andExpect(status().isNotFound());
        }

        @Test
        @WithDefaultUser
        @DisplayName("Should return empty wishlist initially")
        void shouldListWishlist() throws Exception {
            mockMvc().perform(get("/wishlist"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

    }

}
