package com.sashia.ecommerce.catalog.item.dto;

public record ItemVariantAttributeResponse(
        Long attributeId,
        String attributeName,
        Long attributeValueId,
        String value
) {
}
