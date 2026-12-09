package com.sashia.ecommerce.ordering.cart.dto;

import com.sashia.ecommerce.catalog.item.dto.ItemType;

import java.time.LocalDateTime;

public record CartItemResponse(
        Long id,
        ItemType itemType,
        Long itemId,
        Integer quantity,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
