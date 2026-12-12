package com.sashia.ecommerce.storefront.dto;

import com.sashia.ecommerce.pricing.CurrencyCode;

import java.math.BigDecimal;
import java.util.List;

public record StorefrontVariantResponse(
        Long id,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal finalPrice,
        BigDecimal discountAmount,
        CurrencyCode currency,
        List<StorefrontVariantAttributeResponse> attributes
) {
}
