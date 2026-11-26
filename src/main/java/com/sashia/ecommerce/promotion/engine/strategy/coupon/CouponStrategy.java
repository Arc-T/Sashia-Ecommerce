package com.sashia.ecommerce.promotion.engine.strategy.coupon;

import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.engine.effect.FreeShippingEffect;
import com.sashia.ecommerce.promotion.engine.strategy.PromotionStrategy;
import com.sashia.ecommerce.promotion.engine.strategy.discount.DiscountStrategy;
import com.sashia.ecommerce.promotion.type.TypeCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CouponStrategy implements PromotionStrategy<CartPromotionRequest> {

    private static final Logger log = LoggerFactory.getLogger(CouponStrategy.class);

    private final DiscountStrategy discountStrategy;

    public CouponStrategy(DiscountStrategy discountStrategy) {
        this.discountStrategy = discountStrategy;
    }

    @Override
    public TypeCode type() {
        return TypeCode.COUPON;
    }

    @Override
    public void execute(PromotionContext context) {
        log.debug("Executing coupon strategy for promotion: {}", context.getPromotion().getId());
        if (context.getPromotion().getDiscount() != null) {
            discountStrategy.execute(context);
        } else {
            context.addEffect(new FreeShippingEffect(context.getPromotion().getId()));
        }
    }

    @Override
    public CartPromotionRequest getPromotionRequest(PromotionContext context) {
        if (context.getRequest() instanceof CartPromotionRequest request) {
            return request;
        }
        return null;
    }

}
