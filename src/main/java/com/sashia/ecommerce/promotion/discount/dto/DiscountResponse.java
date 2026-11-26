package com.sashia.ecommerce.promotion.discount.dto;

import com.sashia.ecommerce.promotion.discount.type.DiscountTypeCode;

import java.math.BigDecimal;

public record DiscountResponse(
        Long id,
        BigDecimal amount,
        DiscountTypeCode type
) {
}
