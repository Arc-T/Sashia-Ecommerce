package com.sashia.ecommerce.storefront.dto;

import java.util.List;

public record StorefrontProductDetailResponse(
        Long id,
        String title,
        Long categoryId,
        String categoryName,
        boolean featured,
        String description,
        List<String> tags,
        List<StorefrontMediaResponse> media,
        List<StorefrontVariantResponse> variants
) {
}
