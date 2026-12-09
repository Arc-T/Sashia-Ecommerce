package com.sashia.ecommerce.billing.invoice.dto;

import com.sashia.ecommerce.catalog.item.dto.ItemType;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;

public record InvoiceItemResponse(
        Long id,
        ItemType itemType,
        String itemName,
        String itemVariantName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal,
        BigDecimal taxRate,
        BigDecimal taxAmount,
        BigDecimal discountAmount,
        BigDecimal total,
        @Nullable String description
) {
}
