package com.sashia.ecommerce.shop.dto;

import java.time.LocalDateTime;

public record ShopDTO(
        Long id,
        String name,
        String phone,
        ShopStatus status,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime deletedAt
) {
}
