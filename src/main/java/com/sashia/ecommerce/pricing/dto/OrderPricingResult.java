package com.sashia.ecommerce.pricing.dto;

import com.sashia.ecommerce.pricing.CurrencyCode;

import java.math.BigDecimal;
import java.util.List;

public record OrderPricingResult(
        CurrencyCode currency,
        BigDecimal subtotal,
        BigDecimal deliveryCost,
        BigDecimal deliveryDiscount,
        BigDecimal taxRate,
        BigDecimal taxAmount,
        BigDecimal additionalCharges,
        BigDecimal totalDiscountAmount,
        BigDecimal total,
        List<LinePricingResult> lines
) {
}
