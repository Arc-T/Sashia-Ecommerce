package com.sashia.ecommerce.ordering.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderDTO(
        Long id,
        Long userId,
        String orderNumber,
        BigDecimal totalPrice,
        OrderStatusType status,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
