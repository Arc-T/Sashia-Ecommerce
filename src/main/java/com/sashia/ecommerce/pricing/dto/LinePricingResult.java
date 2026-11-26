package com.sashia.ecommerce.pricing.dto;

import java.math.BigDecimal;

public record LinePricingResult(
        BigDecimal unitPrice,
        int quantity,
        BigDecimal subtotal,
        BigDecimal taxRate,
        BigDecimal taxAmount,
        BigDecimal discountAmount,
        BigDecimal total
) {
}
