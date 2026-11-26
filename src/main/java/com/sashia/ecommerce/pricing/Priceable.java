package com.sashia.ecommerce.pricing;

import java.math.BigDecimal;

public interface Priceable {

    Integer getQuantity();

    BigDecimal getUnitPrice();

    CurrencyCode getCurrency();

    default BigDecimal calculateSubTotal() {
        if (getUnitPrice() == null) {
            return BigDecimal.ZERO;
        }
        int qty = getQuantity() != null && getQuantity() > 0 ? getQuantity() : 0;
        return getUnitPrice().multiply(BigDecimal.valueOf(qty));
    }

}
