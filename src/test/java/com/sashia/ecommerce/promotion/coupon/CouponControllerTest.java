package com.sashia.ecommerce.promotion.coupon;

import com.sashia.ecommerce.catalog.item.dto.ItemType;
import com.sashia.ecommerce.identity.user.User;
import com.sashia.ecommerce.identity.user.UserRepository;
import com.sashia.ecommerce.ordering.delivery.DeliveryDetails;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryMethod;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryOption;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryOptionRepository;
import com.sashia.ecommerce.pricing.CurrencyCode;
import com.sashia.ecommerce.ordering.order.Order;
import com.sashia.ecommerce.ordering.order.OrderRepository;
import com.sashia.ecommerce.ordering.order.PricingDetails;
import com.sashia.ecommerce.ordering.order.dto.OrderStatusType;
import com.sashia.ecommerce.promotion.PromotionRepository;
import com.sashia.ecommerce.promotion.coupon.dto.CouponCreateRequest;
import com.sashia.ecommerce.promotion.coupon.dto.CouponResponse;
import com.sashia.ecommerce.promotion.coupon.dto.CouponUpdateRequest;
import com.sashia.shared.BaseControllerTest;
import com.sashia.shared.WithDefaultUser;
import com.sashia.shared.exception.BusinessRuleException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Coupon Controller Tests")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class CouponControllerTest extends BaseControllerTest {

    private static final String BASE_URL = "/coupons";
    private static final Long EXISTING_PROMOTION_ID = 1L;
    private static final Long NON_EXISTENT_ID = 999999L;

    @Autowired
    private CouponService couponService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeliveryOptionRepository deliveryOptionRepository;

    @Autowired
    private PromotionRepository promotionRepository;

    @Nested
    @DisplayName("GET " + BASE_URL)
    class GetAllCoupons {

        @Test
        @WithMockUser(authorities = "READ_ALL_COUPONS")
        @DisplayName("Should return all coupons with status 200")
        void shouldReturnAllCoupons() throws Exception {
            mockMvc().perform(get(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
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
        @WithMockUser(authorities = "READ_ALL_COUPONS")
        @DisplayName("Should support pagination parameters")
        void shouldSupportPagination() throws Exception {
            mockMvc().perform(get(BASE_URL)
                            .param("page", "0")
                            .param("size", "5")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.page.number").value(0))
                    .andExpect(jsonPath("$.page.size").value(5));
        }

    }

    @Nested
    @DisplayName("GET " + BASE_URL + "/{id}")
    class GetCouponById {

        @Test
        @WithMockUser(authorities = "READ_COUPON")
        @DisplayName("Should return coupon when ID exists")
        void shouldReturnCoupon_whenIdExists() throws Exception {
            Long couponId = couponService.create(new CouponCreateRequest(
                    "GETBYID10",
                    EXISTING_PROMOTION_ID,
                    50,
                    1,
                    true,
                    LocalDateTime.of(2026, 1, 1, 0, 0),
                    LocalDateTime.of(2029, 12, 31, 23, 59)
            ));

            mockMvc().perform(get(BASE_URL + "/{id}", couponId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(couponId))
                    .andExpect(jsonPath("$.code").value("GETBYID10"))
                    .andExpect(jsonPath("$.promotionId").value(EXISTING_PROMOTION_ID));
        }

        @Test
        @WithMockUser(authorities = "READ_COUPON")
        @DisplayName("Should return 404 when ID does not exist")
        void shouldReturnNotFound_whenIdDoesNotExist() throws Exception {
            mockMvc().perform(get(BASE_URL + "/{id}", NON_EXISTENT_ID)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden_whenUserLacksAuthority() throws Exception {
            mockMvc().perform(get(BASE_URL + "/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());
        }

    }

    @Nested
    @DisplayName("GET " + BASE_URL + "/validate/{code}")
    class ValidateCoupon {

        @Test
        @WithMockUser
        @DisplayName("Should return valid=true when coupon is active and within dates")
        void shouldReturnValid_whenCouponIsValid() throws Exception {
            String code = "VALIDTEST20";
            couponService.create(new CouponCreateRequest(
                    code,
                    EXISTING_PROMOTION_ID,
                    100,
                    1,
                    true,
                    LocalDateTime.of(2026, 1, 1, 0, 0),
                    LocalDateTime.of(2029, 12, 31, 23, 59)
            ));

            mockMvc().perform(get(BASE_URL + "/validate/{code}", code)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.valid").value(true))
                    .andExpect(jsonPath("$.code").value(code))
                    .andExpect(jsonPath("$.promotionId").value(EXISTING_PROMOTION_ID));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return valid=false when coupon does not exist")
        void shouldReturnInvalid_whenCouponDoesNotExist() throws Exception {
            mockMvc().perform(get(BASE_URL + "/validate/{code}", "NONEXISTENT")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.valid").value(false))
                    .andExpect(jsonPath("$.message").value("coupon.not.found"));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return valid=false when coupon is expired")
        void shouldReturnInvalid_whenCouponIsExpired() throws Exception {
            String code = "EXPIRED50";
            couponService.create(new CouponCreateRequest(
                    code,
                    EXISTING_PROMOTION_ID,
                    10,
                    1,
                    true,
                    LocalDateTime.of(2020, 1, 1, 0, 0),
                    LocalDateTime.of(2021, 1, 1, 0, 0)
            ));

            mockMvc().perform(get(BASE_URL + "/validate/{code}", code)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.valid").value(false))
                    .andExpect(jsonPath("$.message").value("coupon.expired"));
        }

        @Test
        @Transactional
        @WithDefaultUser
        @DisplayName("Should return valid=false when user reached usageLimitPerUser")
        void shouldReturnInvalid_whenUserUsageLimitExceeded() throws Exception {
            String code = "USERLIMIT1";
            couponService.create(new CouponCreateRequest(
                    code,
                    EXISTING_PROMOTION_ID,
                    100,
                    1,
                    true,
                    LocalDateTime.of(2026, 1, 1, 0, 0),
                    LocalDateTime.of(2029, 12, 31, 23, 59)
            ));

            User user = userRepository.getReferenceById(1L);
            DeliveryOption delivery = deliveryOptionRepository.getReferenceById(1L);
            var promotion = promotionRepository.getReferenceById(EXISTING_PROMOTION_ID);

            Order priorOrder = new Order();
            priorOrder.setUser(user);
            priorOrder.setDeliveryOption(delivery);
            priorOrder.setItemType(ItemType.PRODUCT);
            priorOrder.setOrderNumber("ORD-LIMIT-1");
            priorOrder.setStatus(OrderStatusType.PENDING);
            priorOrder.setPricing(new PricingDetails(
                    CurrencyCode.IRR,
                    new BigDecimal("100.00"),
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    new BigDecimal("100.00")
            ));
            priorOrder.setDelivery(new DeliveryDetails(
                    DeliveryMethod.SHIPPING,
                    "Test address",
                    "Test user",
                    "09120000000",
                    null
            ));
            priorOrder.setPromotions(Set.of(promotion));
            orderRepository.saveAndFlush(priorOrder);

            mockMvc().perform(get(BASE_URL + "/validate/{code}", code)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.valid").value(false))
                    .andExpect(jsonPath("$.message").value("coupon.user.usage.limit.exceeded"));
        }

        @Test
        @Transactional
        @WithMockUser
        @DisplayName("Should enforce global usageLimit during incrementUsage")
        void shouldThrowWhenIncrementUsageExceedsGlobalLimit() {
            Long couponId = couponService.create(new CouponCreateRequest(
                    "MAXONCE1",
                    EXISTING_PROMOTION_ID,
                    1,
                    1,
                    true,
                    null,
                    null
            ));

            couponService.incrementUsage(couponId);
            assertThatThrownBy(() -> couponService.incrementUsage(couponId))
                    .isInstanceOf(BusinessRuleException.class)
                    .satisfies(ex -> assertThat(((BusinessRuleException) ex).getMessageKey())
                            .isEqualTo("coupon.usage.limit.exceeded"));
        }

        @Test
        @Transactional
        @WithDefaultUser
        @DisplayName("Should enforce usageLimitPerUser during consumeUsage under lock")
        void shouldThrowWhenConsumeUsageExceedsUserLimit() {
            Long couponId = couponService.create(new CouponCreateRequest(
                    "LOCKUSER1",
                    EXISTING_PROMOTION_ID,
                    100,
                    1,
                    true,
                    null,
                    null
            ));

            User user = userRepository.getReferenceById(1L);
            DeliveryOption delivery = deliveryOptionRepository.getReferenceById(1L);
            var promotion = promotionRepository.getReferenceById(EXISTING_PROMOTION_ID);

            Order priorOrder = new Order();
            priorOrder.setUser(user);
            priorOrder.setDeliveryOption(delivery);
            priorOrder.setItemType(ItemType.PRODUCT);
            priorOrder.setOrderNumber("ORD-LOCK-1");
            priorOrder.setStatus(OrderStatusType.PENDING);
            priorOrder.setPricing(new PricingDetails(
                    CurrencyCode.IRR,
                    new BigDecimal("100.00"),
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    new BigDecimal("100.00")
            ));
            priorOrder.setDelivery(new DeliveryDetails(
                    DeliveryMethod.SHIPPING,
                    "Test address",
                    "Test user",
                    "09120000000",
                    null
            ));
            priorOrder.setPromotions(Set.of(promotion));
            orderRepository.saveAndFlush(priorOrder);

            assertThatThrownBy(() -> couponService.consumeUsage(couponId, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .satisfies(ex -> assertThat(((BusinessRuleException) ex).getMessageKey())
                            .isEqualTo("coupon.user.usage.limit.exceeded"));
        }

    }

    @Nested
    @DisplayName("POST " + BASE_URL)
    class CreateCoupon {

        @Test
        @WithMockUser(authorities = "CREATE_COUPON")
        @DisplayName("Should create coupon and return 201 with Location header")
        void shouldCreateCoupon() throws Exception {
            CouponCreateRequest request = new CouponCreateRequest(
                    "CREATECOUPON15",
                    EXISTING_PROMOTION_ID,
                    200,
                    2,
                    true,
                    LocalDateTime.of(2026, 1, 1, 0, 0),
                    LocalDateTime.of(2029, 12, 31, 23, 59)
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", startsWith(BASE_URL + "/")));
        }

        @Test
        @WithMockUser(authorities = "CREATE_COUPON")
        @DisplayName("Should return 422 when coupon code already exists")
        void shouldReturnConflict_whenCodeAlreadyExists() throws Exception {
            String duplicateCode = "DUPCODE100";
            couponService.create(new CouponCreateRequest(
                    duplicateCode,
                    EXISTING_PROMOTION_ID,
                    10,
                    1,
                    true,
                    null,
                    null
            ));

            CouponCreateRequest duplicateRequest = new CouponCreateRequest(
                    duplicateCode,
                    EXISTING_PROMOTION_ID,
                    50,
                    1,
                    true,
                    null,
                    null
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(duplicateRequest)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.error").value("BUSINESS_RULE_VIOLATION"));
        }

        @Test
        @WithMockUser(authorities = "CREATE_COUPON")
        @DisplayName("Should return 400 when code is blank")
        void shouldReturnBadRequest_whenCodeIsBlank() throws Exception {
            CouponCreateRequest request = new CouponCreateRequest(
                    "",
                    EXISTING_PROMOTION_ID,
                    10,
                    1,
                    true,
                    null,
                    null
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
        }

        @Test
        @WithMockUser(authorities = "CREATE_COUPON")
        @DisplayName("Should return 404 when promotion does not exist")
        void shouldReturnNotFound_whenPromotionDoesNotExist() throws Exception {
            CouponCreateRequest request = new CouponCreateRequest(
                    "VALIDCODE123",
                    NON_EXISTENT_ID,
                    10,
                    1,
                    true,
                    null,
                    null
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden_whenUserLacksAuthority() throws Exception {
            CouponCreateRequest request = new CouponCreateRequest(
                    "UNAUTHORIZED99",
                    EXISTING_PROMOTION_ID,
                    10,
                    1,
                    true,
                    null,
                    null
            );

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

    }

    @Nested
    @DisplayName("PUT " + BASE_URL + "/{id}")
    class UpdateCoupon {

        @Test
        @WithMockUser(authorities = "UPDATE_COUPON")
        @DisplayName("Should update coupon and return 204")
        void shouldUpdateCoupon() throws Exception {
            Long couponId = couponService.create(new CouponCreateRequest(
                    "INITIALCODE",
                    EXISTING_PROMOTION_ID,
                    10,
                    1,
                    true,
                    null,
                    null
            ));

            CouponUpdateRequest updateRequest = new CouponUpdateRequest(
                    "UPDATEDCODE",
                    50,
                    2,
                    true,
                    LocalDateTime.of(2026, 1, 1, 0, 0),
                    LocalDateTime.of(2029, 12, 31, 23, 59)
            );

            mockMvc().perform(put(BASE_URL + "/{id}", couponId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(updateRequest)))
                    .andExpect(status().isNoContent());

            CouponResponse updated = couponService.read(couponId).orElseThrow();
            assertAll("Verify updated coupon",
                    () -> assertThat(updated.code()).isEqualTo("UPDATEDCODE"),
                    () -> assertThat(updated.usageLimit()).isEqualTo(50),
                    () -> assertThat(updated.usageLimitPerUser()).isEqualTo(2)
            );
        }

        @Test
        @WithMockUser(authorities = "UPDATE_COUPON")
        @DisplayName("Should return 404 when coupon does not exist")
        void shouldReturnNotFound_whenCouponDoesNotExist() throws Exception {
            CouponUpdateRequest updateRequest = new CouponUpdateRequest(
                    "UPDATEDCODE2",
                    50,
                    2,
                    true,
                    null,
                    null
            );

            mockMvc().perform(put(BASE_URL + "/{id}", NON_EXISTENT_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(updateRequest)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden_whenUserLacksAuthority() throws Exception {
            CouponUpdateRequest updateRequest = new CouponUpdateRequest(
                    "UPDATEDCODE3",
                    50,
                    2,
                    true,
                    null,
                    null
            );

            mockMvc().perform(put(BASE_URL + "/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(updateRequest)))
                    .andExpect(status().isForbidden());
        }

    }

    @Nested
    @DisplayName("DELETE " + BASE_URL + "/{id}")
    class DeleteCoupon {

        @Test
        @WithMockUser(authorities = "DELETE_COUPON")
        @DisplayName("Should delete coupon and return 204")
        void shouldDeleteCoupon() throws Exception {
            Long couponId = couponService.create(new CouponCreateRequest(
                    "DELETECODE",
                    EXISTING_PROMOTION_ID,
                    10,
                    1,
                    true,
                    null,
                    null
            ));

            mockMvc().perform(delete(BASE_URL + "/{id}", couponId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNoContent());

            assertThat(couponService.read(couponId)).isEmpty();
        }

        @Test
        @WithMockUser(authorities = "DELETE_COUPON")
        @DisplayName("Should return 404 when coupon does not exist")
        void shouldReturnNotFound_whenCouponDoesNotExist() throws Exception {
            mockMvc().perform(delete(BASE_URL + "/{id}", NON_EXISTENT_ID)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks authority")
        void shouldReturnForbidden_whenUserLacksAuthority() throws Exception {
            mockMvc().perform(delete(BASE_URL + "/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());
        }

    }

}
