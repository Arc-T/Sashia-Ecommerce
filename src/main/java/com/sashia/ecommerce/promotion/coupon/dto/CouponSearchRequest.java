package com.sashia.ecommerce.promotion.coupon.dto;

public record CouponSearchRequest(
        String code,
        Long promotionId,
        Boolean isActive
) {
}
