package com.sashia.ecommerce.catalog.item;

import com.sashia.ecommerce.catalog.item.dto.ItemVariantAttributeResponse;
import com.sashia.ecommerce.catalog.item.dto.PriceResponse;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record ItemVariantResponse(
        Long id,
        Integer quantity,
        PriceResponse priceable,
        @Nullable List<ItemVariantAttributeResponse> attributes
) {
    public ItemVariantResponse(Long id, Integer quantity, PriceResponse priceable) {
        this(id, quantity, priceable, null);
    }
}
