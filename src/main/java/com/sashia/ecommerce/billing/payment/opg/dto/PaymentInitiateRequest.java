package com.sashia.ecommerce.billing.payment.opg.dto;

import com.sashia.ecommerce.billing.payment.opg.PaymentGatewayType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;

/**
 * Provider-agnostic request to start a payment at a gateway.
 */
public record PaymentInitiateRequest(
        @NotNull(message = "{payment.gateway.required}") @NonNull PaymentGatewayType gatewayType,
        @NotNull(message = "{payment.orderId.required}") @NonNull Long orderId,
        @NotNull(message = "{payment.amount.required}") @NonNull @Positive BigDecimal amount,
        @Nullable String description,
        @Nullable String callbackUrl,
        @Nullable String mobile,
        @Nullable String email
) {
}
