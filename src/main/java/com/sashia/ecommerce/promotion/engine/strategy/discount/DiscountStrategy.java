package com.sashia.ecommerce.promotion.engine.strategy.discount;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.pricing.Priceable;
import com.sashia.ecommerce.promotion.discount.Discount;
import com.sashia.ecommerce.promotion.discount.type.DiscountTypeCode;
import com.sashia.ecommerce.promotion.engine.context.PromotableType;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.engine.dto.DiscountedItemVariant;
import com.sashia.ecommerce.promotion.engine.effect.DiscountEffect;
import com.sashia.ecommerce.promotion.engine.strategy.PromotionStrategy;
import com.sashia.ecommerce.promotion.engine.strategy.discount.calculator.FixedDiscountCalculator;
import com.sashia.ecommerce.promotion.engine.strategy.discount.calculator.PercentDiscountCalculator;
import com.sashia.ecommerce.promotion.scope.ScopeCode;
import com.sashia.ecommerce.promotion.type.TypeCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Produces a {@link DiscountEffect} for a discount promotion.
 *
 * <p>The strategy calculates the line-level discount amount for every applicable item
 * (scaling percentage/product discounts by item quantity and capping/distributing
 * cart-scoped fixed discounts across eligible items) and aggregates the results into
 * a single effect.
 */
@Component
public class DiscountStrategy implements PromotionStrategy<CartPromotionRequest> {

    private static final Logger log = LoggerFactory.getLogger(DiscountStrategy.class);

    private final FixedDiscountCalculator fixedDiscountCalculator;
    private final PercentDiscountCalculator percentDiscountCalculator;

    public DiscountStrategy(FixedDiscountCalculator fixedDiscountCalculator, PercentDiscountCalculator percentDiscountCalculator) {
        this.fixedDiscountCalculator = fixedDiscountCalculator;
        this.percentDiscountCalculator = percentDiscountCalculator;
    }

    @Override
    public TypeCode type() {
        return TypeCode.DISCOUNT;
    }

    @Override
    public void execute(PromotionContext context) {

        Discount discount = context.getPromotion().getDiscount();
        boolean isCartFixed = discount.getType().getCode() == DiscountTypeCode.FIXED
                && context.getPromotion().getScope() != null
                && context.getPromotion().getScope().getCode() == ScopeCode.CART;

        BigDecimal remainingCartFixedDiscount = discount.getAmount();
        List<DiscountedItemVariant> discountedItemVariants = new ArrayList<>();

        log.debug("Candidates for discount: {}", context.getCandidateItems(PromotableType.ITEM_VARIANT).entrySet());

        for (Map.Entry<Long, Priceable> candidate : context.getCandidateItems(PromotableType.ITEM_VARIANT).entrySet()) {
            Priceable priceable = candidate.getValue();
            int qty = priceable.getQuantity() != null ? priceable.getQuantity() : 1;

            BigDecimal lineDiscount;
            if (isCartFixed) {
                BigDecimal lineSubtotal = priceable instanceof ItemVariant variant
                        ? variant.calculateSubTotal().subtract(variant.calculateTotalDiscountAmount()).max(BigDecimal.ZERO)
                        : priceable.getUnitPrice().multiply(BigDecimal.valueOf(qty));
                lineDiscount = remainingCartFixedDiscount.min(lineSubtotal).max(BigDecimal.ZERO);
                remainingCartFixedDiscount = remainingCartFixedDiscount.subtract(lineDiscount).max(BigDecimal.ZERO);
            } else {
                BigDecimal unitDiscount = switch (discount.getType().getCode()) {
                    case FIXED -> fixedDiscountCalculator.calculate(priceable, discount);
                    case PERCENT -> percentDiscountCalculator.calculate(priceable, discount);
                };
                lineDiscount = unitDiscount.multiply(BigDecimal.valueOf(qty));
            }

            if (lineDiscount.compareTo(BigDecimal.ZERO) > 0) {
                log.debug("Discounted item: {}, lineDiscount={}", priceable, lineDiscount);
                discountedItemVariants.add(new DiscountedItemVariant(candidate.getKey(), lineDiscount));
            }
        }

        if (!discountedItemVariants.isEmpty()) {
            context.addEffect(
                    new DiscountEffect(
                            context.getPromotion().getId(),
                            discountedItemVariants
                    )
            );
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
