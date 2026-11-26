package com.sashia.ecommerce.pricing;

import com.sashia.shared.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Immutable monetary value pairing a currency-scaled {@link BigDecimal} amount with a {@link CurrencyCode}.
 */
public record Money(BigDecimal amount, CurrencyCode currency) {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    public Money {
        if (currency == null) {
            throw new BusinessRuleException("pricing.currency.required");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("pricing.amount.negative");
        }
        amount = currency.round(amount);
    }

    public static Money of(BigDecimal amount, CurrencyCode currency) {
        return new Money(amount, currency);
    }

    public static Money zero(CurrencyCode currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), this.currency);
    }

    public Money subtractClamped(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.subtract(other.amount).max(BigDecimal.ZERO), this.currency);
    }

    public Money multiply(int quantity) {
        if (quantity < 0) {
            throw new BusinessRuleException("pricing.quantity.negative");
        }
        return new Money(this.amount.multiply(BigDecimal.valueOf(quantity)), this.currency);
    }

    public Money min(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount) <= 0 ? this : other;
    }

    public Money percentage(BigDecimal ratePercent) {
        if (ratePercent == null || ratePercent.compareTo(BigDecimal.ZERO) <= 0) {
            return zero(this.currency);
        }
        BigDecimal computed = this.amount.multiply(ratePercent)
                .divide(ONE_HUNDRED, this.currency.scale(), RoundingMode.HALF_UP);
        return new Money(computed, this.currency);
    }

    public void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "other money must not be null");
        requireSameCurrency(other.currency);
    }

    public void requireSameCurrency(CurrencyCode otherCurrency) {
        if (otherCurrency == null) {
            throw new BusinessRuleException("pricing.currency.required");
        }
        if (this.currency != otherCurrency) {
            throw new BusinessRuleException("pricing.currency.mismatch");
        }
    }

}
