package com.sashia.ecommerce.promotion.engine.strategy.shipping;

import com.sashia.ecommerce.ordering.delivery.option.DeliveryOption;
import com.sashia.ecommerce.pricing.Priceable;
import com.sashia.ecommerce.promotion.discount.Discount;
import com.sashia.ecommerce.promotion.engine.context.PromotableType;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.DeliveryPromotionRequest;
import com.sashia.ecommerce.promotion.engine.effect.DeliveryDiscountEffect;
import com.sashia.ecommerce.promotion.engine.effect.FreeShippingEffect;
import com.sashia.ecommerce.promotion.engine.strategy.PromotionStrategy;
import com.sashia.ecommerce.promotion.engine.strategy.discount.calculator.DiscountCalculator;
import com.sashia.ecommerce.promotion.engine.strategy.discount.calculator.FixedDiscountCalculator;
import com.sashia.ecommerce.promotion.engine.strategy.discount.calculator.PercentDiscountCalculator;
import com.sashia.ecommerce.promotion.type.TypeCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class DeliveryDiscountStrategy implements PromotionStrategy<DeliveryPromotionRequest> {

    private static final Logger log = LoggerFactory.getLogger(DeliveryDiscountStrategy.class);

    private final FixedDiscountCalculator fixedDiscountCalculator;
    private final PercentDiscountCalculator percentDiscountCalculator;

    public DeliveryDiscountStrategy(
            FixedDiscountCalculator fixedDiscountCalculator,
            PercentDiscountCalculator percentDiscountCalculator
    ) {
        this.fixedDiscountCalculator = fixedDiscountCalculator;
        this.percentDiscountCalculator = percentDiscountCalculator;
    }

    @Override
    public TypeCode type() {
        return TypeCode.SHIPPING;
    }

    @Override
    public void execute(PromotionContext context) {
        Long promotionId = context.getPromotion().getId();
        Discount discount = context.getPromotion().getDiscount();

        if (discount == null || discount.getType() == null) {
            log.debug("Executing full shipping discount for promotion: {}", promotionId);
            context.addEffect(new FreeShippingEffect(promotionId));
            return;
        }

        DiscountCalculator calculator = switch (discount.getType().getCode()) {
            case FIXED -> fixedDiscountCalculator;
            case PERCENT -> percentDiscountCalculator;
        };

        Map<Long, BigDecimal> discountedDeliveries = new LinkedHashMap<>();
        for (Map.Entry<Long, Priceable> candidate : context.getCandidateItems(PromotableType.SHIPPING).entrySet()) {
            if (candidate.getValue() instanceof DeliveryOption option && option.getCost() != null) {
                BigDecimal amount = calculator.calculate(option, discount);
                discountedDeliveries.put(candidate.getKey(), amount);
            }
        }

        if (!discountedDeliveries.isEmpty()) {
            log.debug("Executing partial shipping discount for promotion {}: {}", promotionId, discountedDeliveries);
            context.addEffect(new DeliveryDiscountEffect(promotionId, discountedDeliveries));
        }
    }

    @Override
    public DeliveryPromotionRequest getPromotionRequest(PromotionContext context) {
        if (context.getRequest() instanceof DeliveryPromotionRequest request) {
            return request;
        }
        return null;
    }

}
