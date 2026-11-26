package com.sashia.ecommerce.promotion.engine.effect;

import java.math.BigDecimal;

public record BuyXGetYEffect(
        Long promotionId,
        Long itemVariantId,
        Integer rewardedQuantity,
        BigDecimal discountAmount
) implements PromotionEffect {
}
