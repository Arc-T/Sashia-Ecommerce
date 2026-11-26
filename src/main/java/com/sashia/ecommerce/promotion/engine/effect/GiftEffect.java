package com.sashia.ecommerce.promotion.engine.effect;

import java.math.BigDecimal;

public record GiftEffect(Long promotionId, Long itemVariantId, BigDecimal discountAmount)
        implements PromotionEffect {
}
