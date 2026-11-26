package com.sashia.ecommerce.promotion.engine.effect;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryOption;
import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.engine.context.PromotableType;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.AppliedPromotion;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.engine.dto.DeliveryPromotionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class PromotionEffectApplierImpl implements PromotionEffectApplier {

    private static final Logger log = LoggerFactory.getLogger(PromotionEffectApplierImpl.class);
    private static final PromotableType DISCOUNT_PROMOTION_EFFECT_PROMOTABLE_TYPE = PromotableType.ITEM_VARIANT;

    @Override
    public void apply(PromotionContext context) {
        log.debug("Applicable items: {}", context.getCandidates());

        for (PromotionEffect effect : context.getEffects()) {
            applyEffect(effect, context);
        }
    }

    private void applyEffect(PromotionEffect effect, PromotionContext context) {
        switch (effect) {
            case FreeShippingEffect shippingEffect -> applyFreeShippingEffect(shippingEffect, context);
            case DeliveryDiscountEffect deliveryDiscountEffect ->
                    applyDeliveryDiscountEffect(deliveryDiscountEffect, context);
            case BuyXGetYEffect buyXGetYEffect -> applyBuyXGetYEffect(buyXGetYEffect, context);
            case GiftEffect giftEffect -> applyGiftEffect(giftEffect, context);
            case DiscountEffect discountEffect -> applyDiscountEffect(discountEffect, context);
        }
    }

    private void applyBuyXGetYEffect(BuyXGetYEffect effect, PromotionContext context) {
        log.debug("Applying buy-x-get-y effect: {}", effect);
        applyLineDiscountByVariantId(effect.itemVariantId(), effect.discountAmount(), context);
    }

    private void applyGiftEffect(GiftEffect effect, PromotionContext context) {
        log.debug("Applying gift effect: {}", effect);
        applyLineDiscountByVariantId(effect.itemVariantId(), effect.discountAmount(), context);
    }

    private void applyDiscountEffect(DiscountEffect effect, PromotionContext context) {
        log.debug("Discounted items: {}", effect.discountedItemVariants());
        Map<Long, ItemVariant> priceableItemVariants = extractCandidateVariants(context);

        for (var discountedItemVariant : effect.discountedItemVariants()) {
            ItemVariant itemVariant = priceableItemVariants.get(discountedItemVariant.itemVariantId());
            if (itemVariant != null) {
                applyLineDiscountToVariant(itemVariant, context.getPromotion(), discountedItemVariant.amount());
            }
        }
    }

    private void applyLineDiscountByVariantId(Long itemVariantId, BigDecimal rawDiscountAmount, PromotionContext context) {
        ItemVariant itemVariant = extractCandidateVariants(context).get(itemVariantId);
        if (itemVariant != null) {
            applyLineDiscountToVariant(itemVariant, context.getPromotion(), rawDiscountAmount);
        }
    }

    private void applyLineDiscountToVariant(ItemVariant itemVariant, Promotion promotion, BigDecimal rawLineDiscountAmount) {
        if (itemVariant.getUnitPrice() == null || rawLineDiscountAmount == null) {
            return;
        }

        int qty = itemVariant.getQuantity() != null ? itemVariant.getQuantity() : 1;
        BigDecimal lineSubtotal = itemVariant.getUnitPrice().multiply(BigDecimal.valueOf(qty));
        BigDecimal previousLineDiscount = itemVariant.getAppliedPromotions().stream()
                .map(AppliedPromotion::discountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal remainingLineTotal = lineSubtotal.subtract(previousLineDiscount).max(BigDecimal.ZERO);
        BigDecimal currentUnitPrice = previousLineDiscount.signum() == 0
                ? itemVariant.getUnitPrice()
                : remainingLineTotal.divide(BigDecimal.valueOf(qty), 2, RoundingMode.HALF_UP);

        BigDecimal discountToApply = rawLineDiscountAmount.min(remainingLineTotal).max(BigDecimal.ZERO);
        BigDecimal remainingAfter = remainingLineTotal.subtract(discountToApply).max(BigDecimal.ZERO);
        BigDecimal priceAfter = remainingAfter.divide(BigDecimal.valueOf(qty), 2, RoundingMode.HALF_UP);

        itemVariant.addAppliedPromotion(
                new AppliedPromotion(
                        promotion,
                        discountToApply,
                        currentUnitPrice,
                        priceAfter
                )
        );
    }

    private void applyFreeShippingEffect(FreeShippingEffect effect, PromotionContext context) {
        Promotion promotion = context.getPromotion();
        log.debug("Applying free shipping effect: {}", effect);

        for (DeliveryOption deliveryOption : extractDeliveryOptions(context)) {
            if (deliveryOption.getCost() != null) {
                applyDiscountToDeliveryOption(deliveryOption, promotion, deliveryOption.getCost());
            }
        }
    }

    private void applyDeliveryDiscountEffect(DeliveryDiscountEffect effect, PromotionContext context) {
        Promotion promotion = context.getPromotion();
        log.debug("Applying delivery discount effect: {}", effect);

        for (Map.Entry<Long, BigDecimal> entry : effect.discountedDeliveries().entrySet()) {
            var priceable = context.getCandidateItems(PromotableType.SHIPPING).get(entry.getKey());
            if (priceable instanceof DeliveryOption deliveryOption && deliveryOption.getCost() != null) {
                applyDiscountToDeliveryOption(deliveryOption, promotion, entry.getValue());
            }
        }
    }

    private void applyDiscountToDeliveryOption(DeliveryOption deliveryOption, Promotion promotion, BigDecimal requestedDiscount) {
        BigDecimal previousTotalDiscount = deliveryOption.getAppliedPromotions().stream()
                .map(AppliedPromotion::discountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal currentCost = deliveryOption.getCost().subtract(previousTotalDiscount).max(BigDecimal.ZERO);
        BigDecimal discountToApply = requestedDiscount.min(currentCost).max(BigDecimal.ZERO);
        BigDecimal costAfter = currentCost.subtract(discountToApply).max(BigDecimal.ZERO);

        deliveryOption.addAppliedPromotion(
                new AppliedPromotion(
                        promotion,
                        discountToApply,
                        currentCost,
                        costAfter
                )
        );
    }

    private List<DeliveryOption> extractDeliveryOptions(PromotionContext context) {
        if (context.getRequest() instanceof CartPromotionRequest cartRequest) {
            return cartRequest.deliveryOption() != null ? List.of(cartRequest.deliveryOption()) : List.of();
        }
        if (context.getRequest() instanceof DeliveryPromotionRequest deliveryRequest) {
            return deliveryRequest.deliveryOptions();
        }
        return List.of();
    }

    private Map<Long, ItemVariant> extractCandidateVariants(PromotionContext context) {
        return context.getCandidateItems(DISCOUNT_PROMOTION_EFFECT_PROMOTABLE_TYPE)
                .entrySet()
                .stream()
                .collect(
                        Collectors.toUnmodifiableMap(
                                Map.Entry::getKey,
                                priceable -> (ItemVariant) priceable.getValue()
                        )
                );
    }

}
