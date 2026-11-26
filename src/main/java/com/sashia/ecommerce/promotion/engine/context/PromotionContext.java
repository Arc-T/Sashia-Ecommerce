package com.sashia.ecommerce.promotion.engine.context;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryOption;
import com.sashia.ecommerce.pricing.Priceable;
import com.sashia.ecommerce.promotion.Promotable;
import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.engine.dto.*;
import com.sashia.ecommerce.promotion.engine.effect.PromotionEffect;
import lombok.Getter;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PromotionContext {

    /**
     * The promotion currently being evaluated.
     */
    @Getter
    private final Promotion promotion;

    /**
     * Original request passed into the promotion engine.
     */
    @Getter
    private final PromotionRequest request;

    /**
     * Candidates that are still eligible for the current promotion.
     *
     * <p>The candidate list is initialized with requested items and is
     * progressively narrowed by target matchers and condition evaluators.
     */
    @Getter
    private final Map<PromotableType, PromotionCandidates> candidates = new LinkedHashMap<>();

    /**
     * Effects produced while executing the promotion strategy.
     *
     * <p>These effects are later consumed by the {@code PromotionEffectApplier}
     * to update the final {@code PromotionResult}.
     */
    private final List<PromotionEffect> effects = new ArrayList<>();

    public PromotionContext(Promotion promotion, PromotionRequest request) {
        this.promotion = promotion;
        this.request = request;
        initialCandidateMaps();
    }

    /* *********************************** HELPERS ************************************ */

    public boolean isCandidatesEmpty() {
        return candidates.values().stream()
                .noneMatch(PromotionCandidates::hasCandidate);
    }

    private void initialCandidateMaps() {
        if (request instanceof CartPromotionRequest cartRequest) {
            DeliveryOption deliveryOption = cartRequest.deliveryOption();
            List<ItemVariant> itemVariants = cartRequest.itemVariants();

            Map<Long, Priceable> eligibleVariants = itemVariants.stream()
                    .filter(this::isEligibleForPromotion)
                    .collect(Collectors.toMap(ItemVariant::getId, Function.identity()));
            candidates.put(PromotableType.ITEM_VARIANT, new PromotionCandidates(eligibleVariants));

            Map<Long, Priceable> shippingCandidates = new HashMap<>();
            if (deliveryOption != null && isEligibleForPromotion(deliveryOption)) {
                shippingCandidates.put(deliveryOption.getId(), deliveryOption);
            }
            candidates.put(PromotableType.SHIPPING, new PromotionCandidates(shippingCandidates));

        } else if (request instanceof ItemPromotionRequest(List<ItemVariant> itemVariants)) {
            Map<Long, Priceable> eligibleVariants = itemVariants.stream()
                    .filter(this::isEligibleForPromotion)
                    .collect(Collectors.toMap(ItemVariant::getId, Function.identity()));
            candidates.put(PromotableType.ITEM_VARIANT, new PromotionCandidates(eligibleVariants));

        } else if (request instanceof DeliveryPromotionRequest(List<DeliveryOption> itemDeliveries)) {
            Map<Long, Priceable> eligibleDeliveries = itemDeliveries.stream()
                    .filter(this::isEligibleForPromotion)
                    .collect(Collectors.toMap(DeliveryOption::getId, Function.identity()));
            candidates.put(PromotableType.SHIPPING, new PromotionCandidates(eligibleDeliveries));
        }
    }

    private boolean isEligibleForPromotion(Promotable promotable) {
        if (promotable == null) {
            return false;
        }
        List<AppliedPromotion> applied = promotable.getAppliedPromotions();
        if (applied == null || applied.isEmpty()) {
            return true;
        }
        boolean hasNonStackable = applied.stream().anyMatch(ap -> !ap.promotion().isStackable());
        if (hasNonStackable) {
            return false;
        }
        return promotion.isStackable();
    }

    public List<PromotionEffect> getEffects() {
        return Collections.unmodifiableList(effects);
    }

    public void addEffect(PromotionEffect effect) {
        effects.add(effect);
    }

    public Map<Long, Priceable> getCandidateItems(PromotableType promotableType) {
        PromotionCandidates pc = candidates.get(promotableType);
        return pc != null ? pc.candidates() : Map.of();
    }

    public void clearAndAddCandidates(PromotableType promotableType, Map<Long, ? extends Priceable> newCandidates) {
        PromotionCandidates pc = this.candidates.get(promotableType);
        if (pc != null) {
            pc.keepCandidates(newCandidates);
        } else {
            this.candidates.put(promotableType, new PromotionCandidates(new HashMap<>(newCandidates)));
        }
    }

}
