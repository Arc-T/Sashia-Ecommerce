package com.sashia.ecommerce.storefront.dto;

import java.util.List;

public record StorefrontFiltersResponse(
        List<StorefrontCategoryResponse> categories,
        List<StorefrontAttributeFilterResponse> attributes,
        List<StorefrontTagResponse> tags
) {
}
