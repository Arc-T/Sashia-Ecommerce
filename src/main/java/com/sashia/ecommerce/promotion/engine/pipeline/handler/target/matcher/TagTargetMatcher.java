package com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.pricing.Priceable;
import com.sashia.ecommerce.promotion.engine.context.PromotableType;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.PromotionTargetMatcher;
import com.sashia.ecommerce.promotion.target.Target;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class TagTargetMatcher implements PromotionTargetMatcher {

    private static final PromotableType TAG_TARGET_MATCHER_PROMOTABLE_TYPE = PromotableType.ITEM_VARIANT;
    private static final Logger log = LoggerFactory.getLogger(TagTargetMatcher.class);

    @Override
    public TargetTypeCode type() {
        return TargetTypeCode.TAG;
    }

    @Override
    public void match(Set<Target> targets, PromotionContext context) {
        Set<Long> targetReferenceIds = targets.stream()
                .map(Target::getReferenceId)
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());

        Map<Long, Priceable> matchedTargets = context.getCandidateItems(TAG_TARGET_MATCHER_PROMOTABLE_TYPE)
                .values()
                .stream()
                .map(priceable -> ((ItemVariant) priceable))
                .filter(itemVariant -> itemVariant.getItem() != null
                        && itemVariant.getItem().getTags() != null
                        && itemVariant.getItem().getTags().stream().anyMatch(tag -> targetReferenceIds.contains(tag.getId())))
                .collect(Collectors.toUnmodifiableMap(
                        ItemVariant::getId,
                        Function.identity()
                ));

        log.debug("Matched {} items for tags {}", matchedTargets.size(), targetReferenceIds);

        context.clearAndAddCandidates(TAG_TARGET_MATCHER_PROMOTABLE_TYPE, matchedTargets);
    }

}
