package com.sashia.ecommerce.storefront.dto;

public record StorefrontCategoryResponse(
        Long id,
        String name,
        String url,
        String icon,
        Long parentId,
        Integer displayOrder,
        String description
) {
}
