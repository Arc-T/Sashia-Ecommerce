package com.sashia.ecommerce.promotion.coupon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

public record CouponCreateRequest(
        @NotBlank(message = "{coupon.code.required}")
        @Size(min = 3, max = 50, message = "{coupon.code.size}")
        String code,

        @NotNull(message = "{coupon.promotionId.required}")
        Long promotionId,

        @Nullable
        @Positive(message = "{coupon.usageLimit.positive}")
        Integer usageLimit,

        @Nullable
        @Positive(message = "{coupon.usageLimitPerUser.positive}")
        Integer usageLimitPerUser,

        @NotNull(message = "{coupon.active.required}")
        Boolean isActive,

        @Nullable
        LocalDateTime validFrom,

        @Nullable
        LocalDateTime validUntil
) {
}
