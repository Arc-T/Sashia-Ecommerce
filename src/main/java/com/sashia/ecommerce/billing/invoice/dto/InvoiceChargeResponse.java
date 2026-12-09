package com.sashia.ecommerce.billing.invoice.dto;

import com.sashia.ecommerce.billing.invoice.InvoiceChargeType;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;

public record InvoiceChargeResponse(
        Long id,
        InvoiceChargeType type,
        BigDecimal amount,
        @Nullable String description
) {
}
