package com.sashia.ecommerce.promotion.discount.dto;

import com.sashia.ecommerce.promotion.discount.type.DiscountTypeCode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record DiscountRequest(
        @NotNull(message = "{promotion.discount.amount.required}")
        @Positive(message = "{promotion.discount.amount.positive}")
        BigDecimal amount,

        @NotNull(message = "{promotion.discount.type.required}")
        DiscountTypeCode type
) {
}
