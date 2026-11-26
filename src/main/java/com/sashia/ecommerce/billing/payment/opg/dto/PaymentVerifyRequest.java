package com.sashia.ecommerce.billing.payment.opg.dto;

import com.sashia.ecommerce.billing.payment.opg.PaymentGatewayType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.jspecify.annotations.NonNull;

/**
 * Provider-agnostic request to verify a payment after the user returns from the gateway.
 */
public record PaymentVerifyRequest(
        @NotNull(message = "{payment.gateway.required}") @NonNull PaymentGatewayType gatewayType,
        @NotBlank(message = "{payment.authority.required}") String authority,
        @NotNull(message = "{payment.amount.required}") @NonNull @Positive Long amount,
        @NotNull(message = "{payment.orderId.required}") @NonNull Long orderId
) {
}
