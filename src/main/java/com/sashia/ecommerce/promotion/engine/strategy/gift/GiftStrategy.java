package com.sashia.ecommerce.promotion.engine.strategy.gift;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.pricing.Priceable;
import com.sashia.ecommerce.promotion.engine.context.PromotableType;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.engine.effect.GiftEffect;
import com.sashia.ecommerce.promotion.engine.strategy.PromotionStrategy;
import com.sashia.ecommerce.promotion.engine.strategy.discount.DiscountStrategy;
import com.sashia.ecommerce.promotion.type.TypeCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class GiftStrategy implements PromotionStrategy<CartPromotionRequest> {

    private static final Logger log = LoggerFactory.getLogger(GiftStrategy.class);

    private final DiscountStrategy discountStrategy;

    public GiftStrategy(DiscountStrategy discountStrategy) {
        this.discountStrategy = discountStrategy;
    }

    @Override
    public TypeCode type() {
        return TypeCode.GIFT;
    }

    @Override
    public void execute(PromotionContext context) {
        Long promotionId = context.getPromotion().getId();
        if (context.getPromotion().getDiscount() != null) {
            log.debug("Delegating gift promotion {} to DiscountStrategy", promotionId);
            discountStrategy.execute(context);
            return;
        }

        log.debug("Executing gift promotion strategy for promotion: {}", promotionId);
        for (Map.Entry<Long, Priceable> candidate : context.getCandidateItems(PromotableType.ITEM_VARIANT).entrySet()) {
            if (candidate.getValue() instanceof ItemVariant variant && variant.getUnitPrice() != null) {
                context.addEffect(new GiftEffect(promotionId, variant.getId(), variant.getUnitPrice()));
            }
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
