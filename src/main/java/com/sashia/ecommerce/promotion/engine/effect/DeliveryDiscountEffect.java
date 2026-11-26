package com.sashia.ecommerce.promotion.engine.effect;

import java.math.BigDecimal;
import java.util.Map;

public record DeliveryDiscountEffect(Long promotionId, Map<Long, BigDecimal> discountedDeliveries)
        implements PromotionEffect {
}
