package com.sashia.ecommerce.pricing.internal;

import com.sashia.ecommerce.pricing.*;
import com.sashia.ecommerce.pricing.dto.LinePricingResult;
import com.sashia.ecommerce.pricing.dto.OrderPricingResult;
import com.sashia.ecommerce.pricing.dto.PricingLineRequest;
import com.sashia.shared.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
class PricingServiceImpl implements PricingService {

    private final PricingProperties pricingProperties;

    @Override
    public CurrencyCode resolveConsistentCurrency(Collection<? extends Priceable> items, @Nullable Priceable delivery) {
        CurrencyCode resolved = null;
        if (items != null) {
            for (Priceable item : items) {
                if (item != null) {
                    resolved = mergeCurrency(resolved, item.getCurrency());
                }
            }
        }
        if (delivery != null) {
            resolved = mergeCurrency(resolved, delivery.getCurrency());
        }
        return resolved != null ? resolved : pricingProperties.getDefaultCurrency();
    }

    @Override
    public LinePricingResult calculateLine(PricingLineRequest line, CurrencyCode currency, @Nullable BigDecimal taxRate) {
        if (line == null) {
            throw new BusinessRuleException("pricing.line.required");
        }
        BigDecimal effectiveTaxRate = normalizeRate(taxRate);
        Money unitMoney = Money.of(line.unitPrice(), currency);
        Money subtotal = unitMoney.multiply(line.quantity());
        Money requestedDiscount = Money.of(line.discountAmount(), currency);
        Money appliedDiscount = requestedDiscount.min(subtotal);
        Money netBeforeTax = subtotal.subtractClamped(appliedDiscount);
        Money taxAmount = netBeforeTax.percentage(effectiveTaxRate);
        Money total = netBeforeTax.add(taxAmount);

        return new LinePricingResult(
                unitMoney.amount(),
                line.quantity(),
                subtotal.amount(),
                effectiveTaxRate,
                taxAmount.amount(),
                appliedDiscount.amount(),
                total.amount()
        );
    }

    @Override
    public OrderPricingResult calculateOrder(List<PricingLineRequest> items,
                                             @Nullable PricingLineRequest delivery,
                                             @Nullable BigDecimal additionalCharges) {
        return calculateOrder(items, delivery, additionalCharges, null);
    }

    @Override
    public OrderPricingResult calculateOrder(List<PricingLineRequest> items,
                                             @Nullable PricingLineRequest delivery,
                                             @Nullable BigDecimal additionalCharges,
                                             @Nullable BigDecimal taxRateOverride) {
        CurrencyCode currency = resolveCurrencyFromRequests(items, delivery);
        BigDecimal effectiveTaxRate = taxRateOverride != null
                ? normalizeRate(taxRateOverride)
                : normalizeRate(pricingProperties.getTaxRate());

        List<LinePricingResult> lineResults = new ArrayList<>();
        Money subtotal = Money.zero(currency);
        Money itemDiscountTotal = Money.zero(currency);
        Money taxTotal = Money.zero(currency);
        Money itemsNetTotal = Money.zero(currency);

        if (items != null) {
            for (PricingLineRequest item : items) {
                LinePricingResult line = calculateLine(item, currency, effectiveTaxRate);
                lineResults.add(line);
                subtotal = subtotal.add(Money.of(line.subtotal(), currency));
                itemDiscountTotal = itemDiscountTotal.add(Money.of(line.discountAmount(), currency));
                taxTotal = taxTotal.add(Money.of(line.taxAmount(), currency));
                itemsNetTotal = itemsNetTotal.add(Money.of(line.total(), currency));
            }
        }

        Money deliveryCost = Money.zero(currency);
        Money deliveryDiscount = Money.zero(currency);
        if (delivery != null) {
            Money deliverySubtotal = Money.of(delivery.unitPrice(), currency).multiply(delivery.quantity());
            deliveryDiscount = Money.of(delivery.discountAmount(), currency).min(deliverySubtotal);
            deliveryCost = deliverySubtotal.subtractClamped(deliveryDiscount);
        }

        Money charges = additionalCharges != null
                ? Money.of(additionalCharges, currency)
                : Money.zero(currency);

        Money totalDiscount = itemDiscountTotal.add(deliveryDiscount);
        Money grandTotal = itemsNetTotal.add(deliveryCost).add(charges);

        return new OrderPricingResult(
                currency,
                subtotal.amount(),
                deliveryCost.amount(),
                deliveryDiscount.amount(),
                effectiveTaxRate,
                taxTotal.amount(),
                charges.amount(),
                totalDiscount.amount(),
                grandTotal.amount(),
                List.copyOf(lineResults)
        );
    }

    @Override
    public void verifyExpectedTotal(BigDecimal expectedTotal, BigDecimal actualTotal, CurrencyCode currency) {
        if (expectedTotal == null || actualTotal == null) {
            throw new BusinessRuleException("pricing.total.mismatch");
        }
        CurrencyCode safeCurrency = currency != null ? currency : pricingProperties.getDefaultCurrency();
        if (safeCurrency.round(expectedTotal).compareTo(safeCurrency.round(actualTotal)) != 0) {
            throw new BusinessRuleException("pricing.total.mismatch");
        }
    }

    private CurrencyCode resolveCurrencyFromRequests(
            @Nullable List<PricingLineRequest> items,
            @Nullable PricingLineRequest delivery
    ) {
        CurrencyCode resolved = null;
        if (items != null) {
            for (PricingLineRequest item : items) {
                if (item != null) {
                    resolved = mergeCurrency(resolved, item.currency());
                }
            }
        }
        if (delivery != null) {
            resolved = mergeCurrency(resolved, delivery.currency());
        }
        return resolved != null ? resolved : pricingProperties.getDefaultCurrency();
    }

    private CurrencyCode mergeCurrency(@Nullable CurrencyCode current, @Nullable CurrencyCode candidate) {
        if (candidate == null) {
            return current;
        }
        if (current != null && current != candidate) {
            throw new BusinessRuleException("pricing.currency.mismatch");
        }
        return candidate;
    }

    private BigDecimal normalizeRate(@Nullable BigDecimal rate) {
        if (rate == null) {
            return BigDecimal.ZERO;
        }
        if (rate.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("pricing.amount.negative");
        }
        return rate;
    }

}
