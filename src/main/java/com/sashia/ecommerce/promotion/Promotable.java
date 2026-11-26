package com.sashia.ecommerce.promotion;

import com.sashia.ecommerce.pricing.Priceable;
import com.sashia.ecommerce.promotion.engine.dto.AppliedPromotion;

import java.math.BigDecimal;
import java.util.List;

public interface Promotable extends Priceable {

    List<AppliedPromotion> getAppliedPromotions();

    void addAppliedPromotion(AppliedPromotion appliedPromotion);

    default boolean hasPromotion() {
        return !getAppliedPromotions().isEmpty();
    }

    default BigDecimal calculateTotal() {
        return calculateSubTotal().subtract(calculateTotalDiscountAmount()).max(BigDecimal.ZERO);
    }

    default BigDecimal calculateTotalDiscountAmount() {
        return getAppliedPromotions()
                .stream()
                .map(AppliedPromotion::discountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
