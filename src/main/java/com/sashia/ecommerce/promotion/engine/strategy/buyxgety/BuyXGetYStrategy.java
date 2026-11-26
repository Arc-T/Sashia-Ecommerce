package com.sashia.ecommerce.promotion.engine.strategy.buyxgety;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.pricing.Priceable;
import com.sashia.ecommerce.promotion.buyxgety.BuyXGetY;
import com.sashia.ecommerce.promotion.discount.Discount;
import com.sashia.ecommerce.promotion.engine.context.PromotableType;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.engine.effect.BuyXGetYEffect;
import com.sashia.ecommerce.promotion.engine.strategy.PromotionStrategy;
import com.sashia.ecommerce.promotion.engine.strategy.discount.calculator.FixedDiscountCalculator;
import com.sashia.ecommerce.promotion.engine.strategy.discount.calculator.PercentDiscountCalculator;
import com.sashia.ecommerce.promotion.type.TypeCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class BuyXGetYStrategy implements PromotionStrategy<CartPromotionRequest> {

    private static final Logger log = LoggerFactory.getLogger(BuyXGetYStrategy.class);

    private final FixedDiscountCalculator fixedDiscountCalculator;
    private final PercentDiscountCalculator percentDiscountCalculator;

    public BuyXGetYStrategy(FixedDiscountCalculator fixedDiscountCalculator, PercentDiscountCalculator percentDiscountCalculator) {
        this.fixedDiscountCalculator = fixedDiscountCalculator;
        this.percentDiscountCalculator = percentDiscountCalculator;
    }

    @Override
    public TypeCode type() {
        return TypeCode.BUY_X_GET_Y;
    }

    @Override
    public void execute(PromotionContext context) {
        BuyXGetY rule = context.getPromotion().getBuyXGetY();
        if (rule == null || rule.getBuyQuantity() == null || rule.getRewardQuantity() == null) {
            log.debug("No valid BuyXGetY configuration on promotion: {}", context.getPromotion().getId());
            return;
        }

        int buyQty = rule.getBuyQuantity();
        int rewardQty = rule.getRewardQuantity();
        int setSize = buyQty + rewardQty;
        if (setSize <= 0) {
            return;
        }

        Map<Long, Priceable> candidateItems = context.getCandidateItems(PromotableType.ITEM_VARIANT);
        for (Map.Entry<Long, Priceable> entry : candidateItems.entrySet()) {
            if (entry.getValue() instanceof ItemVariant variant && variant.getUnitPrice() != null) {
                int quantity = variant.getQuantity() != null ? variant.getQuantity() : 1;
                int eligibleSets = quantity / setSize;
                int rewardedUnits = eligibleSets * rewardQty;

                if (rewardedUnits > 0) {
                    BigDecimal unitDiscount;
                    if (rule.isFree() || context.getPromotion().getDiscount() == null) {
                        unitDiscount = variant.getUnitPrice();
                    } else {
                        Discount discount = context.getPromotion().getDiscount();
                        unitDiscount = switch (discount.getType().getCode()) {
                            case FIXED -> fixedDiscountCalculator.calculate(variant, discount);
                            case PERCENT -> percentDiscountCalculator.calculate(variant, discount);
                        };
                    }

                    BigDecimal totalDiscount = unitDiscount.multiply(BigDecimal.valueOf(rewardedUnits));
                    log.debug("BuyXGetY applied for variant {}: {} free/discounted units, discount={}",
                            variant.getId(), rewardedUnits, totalDiscount);

                    context.addEffect(new BuyXGetYEffect(
                            context.getPromotion().getId(),
                            variant.getId(),
                            rewardedUnits,
                            totalDiscount
                    ));
                }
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
