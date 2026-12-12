package com.sashia.ecommerce.catalog.product.dto;

import jakarta.validation.constraints.NotNull;

public record ProductVariantAttributeRequest(
        @NotNull(message = "{attribute.id.required}")
        Long attributeId,
        @NotNull(message = "{attribute.value.id.required}")
        Long attributeValueId
) {
}
