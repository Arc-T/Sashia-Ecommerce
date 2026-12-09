package com.sashia.ecommerce.ordering.cart.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CartResponse(
        Long id,
        List<CartItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
