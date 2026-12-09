package com.sashia.ecommerce.billing.invoice.dto;

import com.sashia.ecommerce.pricing.CurrencyCode;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record InvoiceResponse(
        Long id,
        Long orderId,
        String invoiceNumber,
        CurrencyCode currency,
        BigDecimal subtotal,
        BigDecimal deliveryCost,
        BigDecimal tax,
        BigDecimal additionalCharges,
        BigDecimal discount,
        BigDecimal total,
        String billingAddress,
        String customerName,
        String customerEmail,
        String customerPhone,
        @Nullable String note,
        LocalDateTime issuedAt,
        List<InvoiceItemResponse> items,
        List<InvoiceChargeResponse> charges
) {
}
