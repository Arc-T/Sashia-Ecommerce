package com.sashia.ecommerce.pricing;

import com.sashia.ecommerce.pricing.dto.LinePricingResult;
import com.sashia.ecommerce.pricing.dto.OrderPricingResult;
import com.sashia.ecommerce.pricing.dto.PricingLineRequest;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * Domain service responsible for currency consistency, line calculations, and order total breakdowns.
 */
public interface PricingService {

    /**
     * Resolve a single shared currency across line items and optional delivery, failing on mixed currencies.
     */
    CurrencyCode resolveConsistentCurrency(Collection<? extends Priceable> items, @Nullable Priceable delivery);

    /**
     * Calculate monetary totals, clamped discounts, and taxes for a single pricing line.
     */
    LinePricingResult calculateLine(PricingLineRequest line, CurrencyCode currency, @Nullable BigDecimal taxRate);

    /**
     * Calculate complete order pricing using the configured default tax rate.
     */
    OrderPricingResult calculateOrder(
            List<PricingLineRequest> items,
            @Nullable PricingLineRequest delivery,
            @Nullable BigDecimal additionalCharges
    );

    /**
     * Calculate complete order pricing with an optional tax rate override.
     */
    OrderPricingResult calculateOrder(
            List<PricingLineRequest> items,
            @Nullable PricingLineRequest delivery,
            @Nullable BigDecimal additionalCharges,
            @Nullable BigDecimal taxRateOverride
    );

    /**
     * Verify that the client-submitted checkout total matches the server-computed total for the given currency.
     */
    void verifyExpectedTotal(BigDecimal expectedTotal, BigDecimal actualTotal, CurrencyCode currency);

}
