package com.sashia.ecommerce.ordering.order.dto;

import org.jspecify.annotations.Nullable;

public record OrderSearchDTO(
        @Nullable OrderStatusType status,
        @Nullable String orderNumber
) {
}
