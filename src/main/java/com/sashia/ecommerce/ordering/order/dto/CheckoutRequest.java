package com.sashia.ecommerce.ordering.order.dto;

import com.sashia.ecommerce.billing.payment.dto.PaymentMethodDTO;
import com.sashia.ecommerce.catalog.item.dto.ItemSummaryResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutRequest(
        @Nullable String coupon,
        @Nullable String description,
        @NotNull(message = "{checkout.delivery.required}") @Valid @NonNull ItemDeliveryDto delivery,
        @NotEmpty(message = "{checkout.items.required}") @NonNull List<ItemSummaryResponse> items,
        @NotNull(message = "{checkout.payment.method.required}") @NonNull PaymentMethodDTO paymentMethod,
        @NotNull(message = "{pricing.amount.negative}") @NonNull BigDecimal totalPrice,
        @Nullable String channel) {

    public CheckoutRequest(
            @Nullable String coupon,
            @Nullable String description,
            @NonNull ItemDeliveryDto delivery,
            @NonNull List<ItemSummaryResponse> items,
            @NonNull PaymentMethodDTO paymentMethod,
            @NonNull BigDecimal totalPrice
    ) {
        this(coupon, description, delivery, items, paymentMethod, totalPrice, "WEB");
    }

}
