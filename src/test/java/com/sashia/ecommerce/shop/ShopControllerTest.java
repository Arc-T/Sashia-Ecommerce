package com.sashia.ecommerce.shop;

import com.sashia.ecommerce.shop.dto.ShopCreateRequest;
import com.sashia.ecommerce.shop.dto.ShopDTO;
import com.sashia.ecommerce.shop.dto.ShopStatus;
import com.sashia.ecommerce.shop.dto.ShopUpdateRequest;
import com.sashia.ecommerce.shop.member.ShopMemberService;
import com.sashia.ecommerce.shop.member.dto.ShopMemberCreateRequest;
import com.sashia.shared.BaseControllerTest;
import com.sashia.shared.exception.BusinessRuleException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Shop Controller Tests")
class ShopControllerTest extends BaseControllerTest {

    private static final String BASE_URL = "/shops";
    private static final long EXISTING_SHOP_ID = 1L;
    private static final long VALID_ADDRESS_ID = 1L;
    private static final long EXISTING_USER_ID = 1L;

    @Autowired
    private ShopService shopService;

    @Autowired
    private ShopMemberService shopMemberService;

    @Nested
    @DisplayName("GET " + BASE_URL)
    class GetAllShops {

        @Test
        @WithMockUser(authorities = "READ_ALL_SHOPS")
        @DisplayName("Should return paginated shops")
        void shouldReturnAllShops() throws Exception {
            mockMvc().perform(get(BASE_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden() throws Exception {
            mockMvc().perform(get(BASE_URL)).andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET " + BASE_URL + "/{id}")
    class GetShopById {

        @Test
        @WithMockUser(authorities = "READ_SHOP")
        @DisplayName("Should return shop when id exists")
        void shouldReturnShop() throws Exception {
            mockMvc().perform(get(BASE_URL + "/{id}", EXISTING_SHOP_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(EXISTING_SHOP_ID))
                    .andExpect(jsonPath("$.phone").value("361629708"));
        }

        @Test
        @WithMockUser(authorities = "READ_SHOP")
        @DisplayName("Should return 404 when shop id does not exist")
        void shouldReturnNotFound() throws Exception {
            mockMvc().perform(get(BASE_URL + "/{id}", 0L)).andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("POST / PUT / DELETE " + BASE_URL)
    class MutateShops {

        @Test
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @WithMockUser(authorities = {"CREATE_SHOP", "UPDATE_SHOP", "DELETE_SHOP", "READ_SHOP"})
        @DisplayName("Should create, update, manage members, and soft-delete a shop")
        void shouldCrudShopAndMembers() throws Exception {
            var createReq = new ShopCreateRequest("Test Shop", "09120000001", VALID_ADDRESS_ID, "Stone jewelry shop", ShopStatus.ACTIVE);

            String location = mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(createReq)))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getHeader("Location");

            long shopId = Long.parseLong(location.substring(location.lastIndexOf('/') + 1));

            ShopDTO created = shopService.read(shopId).orElseThrow();
            assertThat(created.name()).isEqualTo("Test Shop");
            assertThat(created.status()).isEqualTo(ShopStatus.ACTIVE);

            var updateReq = new ShopUpdateRequest("Updated Shop", "09120000002", VALID_ADDRESS_ID, "Updated description", null);
            mockMvc().perform(put(BASE_URL + "/{id}", shopId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(updateReq)))
                    .andExpect(status().isNoContent());

            assertThat(shopService.read(shopId).orElseThrow().name()).isEqualTo("Updated Shop");

            shopMemberService.addMember(shopId, EXISTING_USER_ID, "Owner");
            assertThat(shopMemberService.getMembers(shopId)).hasSize(1);
            assertThrows(BusinessRuleException.class, () -> shopMemberService.addMember(shopId, EXISTING_USER_ID, "Dup"));
            shopMemberService.removeMember(shopId, EXISTING_USER_ID);
            assertThat(shopMemberService.getMembers(shopId)).isEmpty();

            mockMvc().perform(delete(BASE_URL + "/{id}", shopId))
                    .andExpect(status().isNoContent());
            assertThat(shopService.read(shopId)).isEmpty();
        }

        @Test
        @WithMockUser(authorities = "CREATE_SHOP")
        @DisplayName("Should return 400 when required fields are missing")
        void shouldReturnBadRequest() throws Exception {
            var invalid = new ShopCreateRequest(null, null, null, null, null);
            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.fieldErrors.name").isArray());
        }
    }

    @Nested
    @DisplayName("GET / POST / DELETE " + BASE_URL + "/{shopId}/members")
    class ShopMembersEndpoints {

        @Test
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @WithMockUser(authorities = {"READ_SHOP", "UPDATE_SHOP"})
        @DisplayName("Should add, list, reject duplicate, and remove shop members via HTTP")
        void shouldManageShopMembers() throws Exception {
            var createReq = new ShopMemberCreateRequest(EXISTING_USER_ID, "Store manager");

            mockMvc().perform(post(BASE_URL + "/{shopId}/members", EXISTING_SHOP_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(createReq)))
                    .andExpect(status().isCreated());

            mockMvc().perform(get(BASE_URL + "/{shopId}/members", EXISTING_SHOP_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].userId").value(EXISTING_USER_ID))
                    .andExpect(jsonPath("$[0].description").value("Store manager"));

            mockMvc().perform(post(BASE_URL + "/{shopId}/members", EXISTING_SHOP_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(createReq)))
                    .andExpect(status().isUnprocessableContent());

            mockMvc().perform(delete(BASE_URL + "/{shopId}/members/{userId}", EXISTING_SHOP_ID, EXISTING_USER_ID))
                    .andExpect(status().isNoContent());

            mockMvc().perform(get(BASE_URL + "/{shopId}/members", EXISTING_SHOP_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden_whenLackingAuthority() throws Exception {
            mockMvc().perform(get(BASE_URL + "/{shopId}/members", EXISTING_SHOP_ID))
                    .andExpect(status().isForbidden());
        }
    }
}
