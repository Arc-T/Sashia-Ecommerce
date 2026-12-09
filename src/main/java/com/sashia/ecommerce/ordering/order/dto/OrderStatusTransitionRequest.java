package com.sashia.ecommerce.ordering.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record OrderStatusTransitionRequest(
        @NotNull(message = "{order.status.required}")
        OrderStatusType status,
        @Nullable @Size(max = 500, message = "{order.description.size}")
        String description
) {
}
