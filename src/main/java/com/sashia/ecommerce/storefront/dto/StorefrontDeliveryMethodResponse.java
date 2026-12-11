package com.sashia.ecommerce.storefront.dto;

import com.sashia.ecommerce.pricing.CurrencyCode;

import java.math.BigDecimal;

public record StorefrontDeliveryMethodResponse(
        Long id,
        String name,
        BigDecimal price,
        CurrencyCode currency,
        String description
) {
}
