package com.sashia.ecommerce.promotion.engine.strategy.shipping;

import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.DeliveryPromotionRequest;
import com.sashia.ecommerce.promotion.engine.effect.FreeShippingEffect;
import com.sashia.ecommerce.promotion.engine.strategy.PromotionStrategy;
import com.sashia.ecommerce.promotion.type.TypeCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ShippingStrategy implements PromotionStrategy<DeliveryPromotionRequest> {

    private static final Logger log = LoggerFactory.getLogger(ShippingStrategy.class);

    @Override
    public TypeCode type() {
        return TypeCode.FREE_SHIPPING;
    }

    @Override
    public void execute(PromotionContext context) {
        log.debug("Executing free shipping strategy for promotion: {}", context.getPromotion().getId());
        context.addEffect(new FreeShippingEffect(context.getPromotion().getId()));
    }

    @Override
    public DeliveryPromotionRequest getPromotionRequest(PromotionContext context) {
        if (context.getRequest() instanceof DeliveryPromotionRequest request) {
            return request;
        }
        return null;
    }

}
