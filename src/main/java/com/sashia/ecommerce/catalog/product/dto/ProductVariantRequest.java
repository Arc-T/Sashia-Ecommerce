package com.sashia.ecommerce.catalog.product.dto;

import com.sashia.ecommerce.pricing.CurrencyCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.List;

public record ProductVariantRequest(
        /* null = new variant. Ignored on create. */
        @Nullable Long id,
        @NotNull(message = "{product.variant.price.required}") @PositiveOrZero
        BigDecimal unitPrice,
        @NotNull(message = "{product.variant.currency.required}")
        CurrencyCode currency,
        @NotNull(message = "{product.variant.stock.required}") @PositiveOrZero
        Integer stock,
        @Nullable @Valid
        List<ProductVariantAttributeRequest> attributes
) {
    public ProductVariantRequest(Long id, BigDecimal unitPrice, CurrencyCode currency, Integer stock) {
        this(id, unitPrice, currency, stock, null);
    }
}
