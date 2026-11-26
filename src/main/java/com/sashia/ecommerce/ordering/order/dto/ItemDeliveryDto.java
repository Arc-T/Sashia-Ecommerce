package com.sashia.ecommerce.ordering.order.dto;

import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.NonNull;

public record ItemDeliveryDto(
        @NotNull(message = "{checkout.delivery.option.required}") @NonNull Long deliveryOptionId,
        String address,
        String receiverName,
        String receiverPhone,
        String receiverEmail) {
}
