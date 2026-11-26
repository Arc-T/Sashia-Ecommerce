package com.sashia.ecommerce.pricing.dto;

import com.sashia.ecommerce.pricing.CurrencyCode;
import com.sashia.ecommerce.pricing.Priceable;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;

public record PricingLineRequest(
        BigDecimal unitPrice,
        int quantity,
        @Nullable CurrencyCode currency,
        BigDecimal discountAmount
) {

    public static PricingLineRequest from(Priceable priceable, @Nullable BigDecimal discountAmount) {
        int qty = priceable.getQuantity() != null ? priceable.getQuantity() : 1;
        BigDecimal unitPrice = priceable.getUnitPrice() != null ? priceable.getUnitPrice() : BigDecimal.ZERO;
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        return new PricingLineRequest(unitPrice, qty, priceable.getCurrency(), discount);
    }

}
