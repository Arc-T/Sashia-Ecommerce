package com.sashia.ecommerce.promotion.promotion;

import com.sashia.ecommerce.promotion.PromotionService;
import com.sashia.ecommerce.promotion.condition.dto.ConditionRequest;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;
import com.sashia.ecommerce.promotion.discount.dto.DiscountRequest;
import com.sashia.ecommerce.promotion.discount.type.DiscountTypeCode;
import com.sashia.ecommerce.promotion.dto.PromotionCreateRequest;
import com.sashia.ecommerce.promotion.dto.PromotionResponse;
import com.sashia.ecommerce.promotion.dto.PromotionUpdateRequest;
import com.sashia.ecommerce.promotion.scope.ScopeCode;
import com.sashia.ecommerce.promotion.target.dto.TargetRequest;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import com.sashia.ecommerce.promotion.type.TypeCode;
import com.sashia.shared.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Promotion Controller Tests")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class PromotionControllerTest extends BaseControllerTest {

    private static final String BASE_URL = "/promotions";
    private static final Long EXISTING_PROMOTION_ID = 1L;
    private static final Long NON_EXISTENT_PROMOTION_ID = 999999L;

    @Autowired
    private PromotionService promotionService;

    @Nested
    @DisplayName("GET " + BASE_URL)
    class GetAllPromotions {

        @Test
        @WithMockUser(authorities = "READ_ALL_PROMOTIONS")
        @DisplayName("Should return all promotions with status 200")
        void shouldReturnAllPromotions() throws Exception {
            mockMvc().perform(get(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content[0].id").value(EXISTING_PROMOTION_ID))
                    .andExpect(jsonPath("$.content[0].name").value("20% OFF Selected Item"));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden_whenUserLacksAuthority() throws Exception {
            mockMvc().perform(get(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(authorities = "READ_ALL_PROMOTIONS")
        @DisplayName("Should support pagination parameters")
        void shouldSupportPagination() throws Exception {
            mockMvc().perform(get(BASE_URL)
                            .param("page", "0")
                            .param("size", "5")
                            .param("sort", "name,asc")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.page.number").value(0))
                    .andExpect(jsonPath("$.page.size").value(5));
        }

        @Test
        @WithMockUser(authorities = "READ_ALL_PROMOTIONS")
        @DisplayName("Should filter promotions by search criteria")
        void shouldFilterPromotionsBySearchCriteria() throws Exception {
            mockMvc().perform(get(BASE_URL)
                            .param("name", "20%")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].name").value("20% OFF Selected Item"));
        }

        @Test
        @WithMockUser(authorities = "READ_ALL_PROMOTIONS")
        @DisplayName("Should return empty page when no promotions match search criteria")
        void shouldReturnEmptyPage_whenNoPromotionsMatch() throws Exception {
            mockMvc().perform(get(BASE_URL)
                            .param("name", "non-existent-promotion")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isEmpty())
                    .andExpect(jsonPath("$.page.totalElements").value(0));
        }

    }

    @Nested
    @DisplayName("GET " + BASE_URL + "/{id}")
    class GetPromotionById {

        @Test
        @WithMockUser(authorities = "READ_PROMOTION")
        @DisplayName("Should return promotion when ID exists")
        void shouldReturnPromotion_whenIdExists() throws Exception {
            mockMvc().perform(get(BASE_URL + "/{id}", EXISTING_PROMOTION_ID)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(EXISTING_PROMOTION_ID))
                    .andExpect(jsonPath("$.name").value("20% OFF Selected Item"))
                    .andExpect(jsonPath("$.type").value("DISCOUNT"))
                    .andExpect(jsonPath("$.scope").value("PRODUCT"))
                    .andExpect(jsonPath("$.discount").isNotEmpty())
                    .andExpect(jsonPath("$.discount.type").value("PERCENT"));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden_whenUserLacksAuthority() throws Exception {
            mockMvc().perform(get(BASE_URL + "/{id}", EXISTING_PROMOTION_ID)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(authorities = "READ_PROMOTION")
        @DisplayName("Should return 404 when promotion ID does not exist")
        void shouldReturnNotFound_whenIdDoesNotExist() throws Exception {
            mockMvc().perform(get(BASE_URL + "/{id}", NON_EXISTENT_PROMOTION_ID)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }

    }

    @Nested
    @DisplayName("POST " + BASE_URL)
    class CreatePromotion {

        @Test
        @WithMockUser(authorities = "CREATE_PROMOTION")
        @DisplayName("Should create promotion with discount and return 201 with Location header")
        void shouldCreatePromotionWithDiscount() throws Exception {
            PromotionCreateRequest request = new PromotionCreateRequest(
                    "Summer Discount 15%",
                    "Special summer sale promotion",
                    10,
                    true,
                    false,
                    TypeCode.DISCOUNT,
                    ScopeCode.PRODUCT,
                    TargetTypeCode.CATEGORY,
                    LocalDateTime.of(2026, 6, 1, 0, 0),
                    LocalDateTime.of(2026, 8, 31, 23, 59),
                    new DiscountRequest(new BigDecimal("15.00"), DiscountTypeCode.PERCENT)
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", startsWith(BASE_URL + "/")));
        }

        @Test
        @WithMockUser(authorities = "CREATE_PROMOTION")
        @DisplayName("Should create free shipping promotion without discount")
        void shouldCreateFreeShippingPromotion() throws Exception {
            PromotionCreateRequest request = new PromotionCreateRequest(
                    "Free Delivery Weekend",
                    "Free shipping on all items",
                    5,
                    true,
                    false,
                    TypeCode.FREE_SHIPPING,
                    ScopeCode.PRODUCT,
                    null,
                    LocalDateTime.of(2026, 6, 1, 0, 0),
                    LocalDateTime.of(2026, 8, 31, 23, 59),
                    null
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", startsWith(BASE_URL + "/")));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden_whenUserLacksAuthority() throws Exception {
            PromotionCreateRequest request = new PromotionCreateRequest(
                    "Unauthorized Promotion",
                    null,
                    1,
                    true,
                    false,
                    TypeCode.FREE_SHIPPING,
                    ScopeCode.PRODUCT,
                    null,
                    LocalDateTime.of(2026, 6, 1, 0, 0),
                    LocalDateTime.of(2026, 8, 31, 23, 59),
                    null
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(authorities = "CREATE_PROMOTION")
        @DisplayName("Should return 400 when name is blank")
        void shouldReturnBadRequest_whenNameIsBlank() throws Exception {
            PromotionCreateRequest request = new PromotionCreateRequest(
                    "",
                    null,
                    1,
                    true,
                    false,
                    TypeCode.FREE_SHIPPING,
                    ScopeCode.PRODUCT,
                    null,
                    LocalDateTime.of(2026, 6, 1, 0, 0),
                    LocalDateTime.of(2026, 8, 31, 23, 59),
                    null
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.fieldErrors.name").isArray());
        }

        @Test
        @WithMockUser(authorities = "CREATE_PROMOTION")
        @DisplayName("Should return 422 when validUntil is before validFrom")
        void shouldReturnUnprocessableEntity_whenValidityPeriodIsInvalid() throws Exception {
            PromotionCreateRequest request = new PromotionCreateRequest(
                    "Invalid Date Promotion",
                    null,
                    1,
                    true,
                    false,
                    TypeCode.FREE_SHIPPING,
                    ScopeCode.PRODUCT,
                    null,
                    LocalDateTime.of(2026, 8, 31, 0, 0),
                    LocalDateTime.of(2026, 6, 1, 0, 0),
                    null
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.error").value("BUSINESS_RULE_VIOLATION"));
        }

        @Test
        @WithMockUser(authorities = "CREATE_PROMOTION")
        @DisplayName("Should return 422 when discount is missing for DISCOUNT type")
        void shouldReturnUnprocessableEntity_whenDiscountMissingForDiscountType() throws Exception {
            PromotionCreateRequest request = new PromotionCreateRequest(
                    "Missing Discount",
                    null,
                    1,
                    true,
                    false,
                    TypeCode.DISCOUNT,
                    ScopeCode.PRODUCT,
                    null,
                    LocalDateTime.of(2026, 6, 1, 0, 0),
                    LocalDateTime.of(2026, 8, 31, 23, 59),
                    null
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.error").value("BUSINESS_RULE_VIOLATION"));
        }

        @Test
        @WithMockUser(authorities = "CREATE_PROMOTION")
        @DisplayName("Should create COUPON promotion with FIRST_PURCHASE condition defaulting operator to EQ")
        void shouldCreateCouponPromotionWithConditionDefaultingOperator() throws Exception {
            PromotionCreateRequest request = new PromotionCreateRequest(
                    "First Purchase Coupon",
                    "Welcome 10% off",
                    15,
                    true,
                    false,
                    TypeCode.COUPON,
                    ScopeCode.CART,
                    TargetTypeCode.MOBILE,
                    LocalDateTime.of(2026, 6, 1, 0, 0),
                    LocalDateTime.of(2026, 8, 31, 23, 59),
                    new DiscountRequest(new BigDecimal("10.00"), DiscountTypeCode.PERCENT),
                    List.of(new ConditionRequest(ConditionTypeCode.FIRST_PURCHASE, null, "true")),
                    null
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", startsWith(BASE_URL + "/")));
        }

        @Test
        @WithMockUser(authorities = "CREATE_PROMOTION")
        @DisplayName("Should return 422 when targets are specified without targetType")
        void shouldReturnUnprocessableEntity_whenTargetsProvidedWithoutTargetType() throws Exception {
            PromotionCreateRequest request = new PromotionCreateRequest(
                    "Invalid Target Promotion",
                    null,
                    1,
                    true,
                    false,
                    TypeCode.FREE_SHIPPING,
                    ScopeCode.CART,
                    null,
                    LocalDateTime.of(2026, 6, 1, 0, 0),
                    LocalDateTime.of(2026, 8, 31, 23, 59),
                    null,
                    null,
                    List.of(new TargetRequest(1L))
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.error").value("BUSINESS_RULE_VIOLATION"));
        }

    }

    @Nested
    @DisplayName("PUT " + BASE_URL + "/{id}")
    class UpdatePromotion {

        @Test
        @WithMockUser(authorities = "UPDATE_PROMOTION")
        @DisplayName("Should update promotion and return 204")
        void shouldUpdatePromotion() throws Exception {
            PromotionCreateRequest createRequest = new PromotionCreateRequest(
                    "Initial Promo to Update",
                    "Initial description",
                    10,
                    true,
                    false,
                    TypeCode.DISCOUNT,
                    ScopeCode.PRODUCT,
                    TargetTypeCode.CATEGORY,
                    LocalDateTime.of(2026, 1, 1, 0, 0),
                    LocalDateTime.of(2029, 12, 31, 23, 59),
                    new DiscountRequest(new BigDecimal("10.00"), DiscountTypeCode.PERCENT)
            );
            Long promoId = promotionService.create(createRequest);

            PromotionUpdateRequest request = new PromotionUpdateRequest(
                    "Updated 25% OFF Item",
                    "Updated promotion description",
                    200,
                    true,
                    true,
                    TypeCode.DISCOUNT,
                    ScopeCode.PRODUCT,
                    TargetTypeCode.CATEGORY,
                    LocalDateTime.of(2026, 1, 1, 0, 0),
                    LocalDateTime.of(2029, 12, 31, 23, 59),
                    new DiscountRequest(new BigDecimal("25.00"), DiscountTypeCode.PERCENT)
            );

            mockMvc().perform(put(BASE_URL + "/{id}", promoId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isNoContent());

            PromotionResponse updated = promotionService.read(promoId).orElseThrow();
            assertAll("Verify updated promotion",
                    () -> assertThat(updated.name()).isEqualTo("Updated 25% OFF Item"),
                    () -> assertThat(updated.priority()).isEqualTo(200),
                    () -> assertThat(updated.isStackable()).isTrue(),
                    () -> assertThat(updated.discount()).isNotNull(),
                    () -> assertThat(updated.discount().amount()).isEqualByComparingTo(new BigDecimal("25.00"))
            );
        }

        @Test
        @WithMockUser(authorities = "UPDATE_PROMOTION")
        @DisplayName("Should return 404 when promotion does not exist")
        void shouldReturnNotFound_whenPromotionDoesNotExist() throws Exception {
            PromotionUpdateRequest request = new PromotionUpdateRequest(
                    "Updated Non-Existent",
                    null,
                    1,
                    true,
                    false,
                    TypeCode.FREE_SHIPPING,
                    ScopeCode.PRODUCT,
                    null,
                    LocalDateTime.of(2026, 1, 1, 0, 0),
                    LocalDateTime.of(2029, 12, 31, 23, 59),
                    null
            );

            mockMvc().perform(put(BASE_URL + "/{id}", NON_EXISTENT_PROMOTION_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden_whenUserLacksAuthority() throws Exception {
            PromotionUpdateRequest request = new PromotionUpdateRequest(
                    "Unauthorized Update",
                    null,
                    1,
                    true,
                    false,
                    TypeCode.FREE_SHIPPING,
                    ScopeCode.PRODUCT,
                    null,
                    LocalDateTime.of(2026, 1, 1, 0, 0),
                    LocalDateTime.of(2029, 12, 31, 23, 59),
                    null
            );

            mockMvc().perform(put(BASE_URL + "/{id}", EXISTING_PROMOTION_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

    }

    @Nested
    @DisplayName("DELETE " + BASE_URL + "/{id}")
    class DeletePromotion {

        @Test
        @WithMockUser(authorities = "DELETE_PROMOTION")
        @DisplayName("Should delete promotion and return 204")
        void shouldDeletePromotion() throws Exception {
            PromotionCreateRequest createRequest = new PromotionCreateRequest(
                    "Promotion to Delete",
                    null,
                    1,
                    true,
                    false,
                    TypeCode.FREE_SHIPPING,
                    ScopeCode.PRODUCT,
                    null,
                    LocalDateTime.of(2026, 1, 1, 0, 0),
                    LocalDateTime.of(2029, 12, 31, 23, 59),
                    null
            );
            Long promotionId = promotionService.create(createRequest);

            mockMvc().perform(delete(BASE_URL + "/{id}", promotionId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNoContent());

            assertThat(promotionService.read(promotionId)).isEmpty();
        }

        @Test
        @WithMockUser(authorities = "DELETE_PROMOTION")
        @DisplayName("Should return 404 when promotion does not exist")
        void shouldReturnNotFound_whenPromotionDoesNotExist() throws Exception {
            mockMvc().perform(delete(BASE_URL + "/{id}", NON_EXISTENT_PROMOTION_ID)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden_whenUserLacksAuthority() throws Exception {
            mockMvc().perform(delete(BASE_URL + "/{id}", EXISTING_PROMOTION_ID)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());
        }

    }

}
