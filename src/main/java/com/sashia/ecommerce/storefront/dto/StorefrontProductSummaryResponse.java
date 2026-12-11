package com.sashia.ecommerce.storefront.dto;

import com.sashia.ecommerce.pricing.CurrencyCode;

import java.math.BigDecimal;
import java.util.List;

public record StorefrontProductSummaryResponse(
        Long id,
        String title,
        Long categoryId,
        String categoryName,
        String thumbnailUrl,
        BigDecimal unitPrice,
        BigDecimal finalPrice,
        CurrencyCode currency,
        boolean inStock,
        List<StorefrontVariantResponse> variants
) {
}
