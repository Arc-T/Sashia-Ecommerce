package com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.pricing.Priceable;
import com.sashia.ecommerce.promotion.engine.context.PromotableType;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.PromotionTargetMatcher;
import com.sashia.ecommerce.promotion.target.Target;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Base target matcher for filtering candidate {@link ItemVariant}s by target reference IDs.
 */
abstract class AbstractItemVariantTargetMatcher implements PromotionTargetMatcher {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public void match(Set<Target> targets, PromotionContext context) {
        Set<Long> targetReferenceIds = targets.stream()
                .map(Target::getReferenceId)
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());

        if (targetReferenceIds.isEmpty()) {
            return;
        }

        Map<Long, Priceable> matchedTargets = context.getCandidateItems(PromotableType.ITEM_VARIANT)
                .values()
                .stream()
                .map(ItemVariant.class::cast)
                .filter(variant -> matchesVariant(variant, targetReferenceIds))
                .collect(Collectors.toUnmodifiableMap(
                        ItemVariant::getId,
                        Function.identity()
                ));

        log.debug("Matched {} items for {} target IDs {}", matchedTargets.size(), type(), targetReferenceIds);
        context.clearAndAddCandidates(PromotableType.ITEM_VARIANT, matchedTargets);
    }

    protected abstract boolean matchesVariant(ItemVariant variant, Set<Long> targetReferenceIds);

}
