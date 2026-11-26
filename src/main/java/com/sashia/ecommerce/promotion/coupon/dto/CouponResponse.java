package com.sashia.ecommerce.promotion.coupon.dto;

import java.time.LocalDateTime;

public record CouponResponse(
        Long id,
        String code,
        Long promotionId,
        String promotionName,
        Integer usageLimit,
        int usageCount,
        Integer usageLimitPerUser,
        Boolean isActive,
        LocalDateTime validFrom,
        LocalDateTime validUntil,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
