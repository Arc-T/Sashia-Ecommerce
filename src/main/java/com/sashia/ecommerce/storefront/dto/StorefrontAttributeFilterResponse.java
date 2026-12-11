package com.sashia.ecommerce.storefront.dto;

import java.util.List;

public record StorefrontAttributeFilterResponse(
        Long id,
        String name,
        Long categoryId,
        List<String> values
) {
}
