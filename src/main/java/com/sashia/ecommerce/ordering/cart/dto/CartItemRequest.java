package com.sashia.ecommerce.ordering.cart.dto;

import com.sashia.ecommerce.catalog.item.dto.ItemType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemRequest(
        @NotNull(message = "{checkout.item.id.required}")
        Long itemId,

        @NotNull(message = "{category.itemType.required}")
        ItemType itemType,

        @NotNull(message = "{checkout.item.variant.quantity.positive}")
        @Min(value = 1, message = "{checkout.item.variant.quantity.positive}")
        Integer quantity
) {
}
