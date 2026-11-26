package com.sashia.ecommerce.pricing;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "ecommerce.pricing")
public class PricingProperties {

    private BigDecimal taxRate = BigDecimal.ZERO;

    private CurrencyCode defaultCurrency = CurrencyCode.IRR;

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate != null ? taxRate : BigDecimal.ZERO;
    }

    public CurrencyCode getDefaultCurrency() {
        return defaultCurrency;
    }

    public void setDefaultCurrency(CurrencyCode defaultCurrency) {
        this.defaultCurrency = defaultCurrency != null ? defaultCurrency : CurrencyCode.IRR;
    }

}
