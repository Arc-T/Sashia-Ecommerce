package com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class AttributeValueTargetMatcher extends AbstractItemVariantTargetMatcher {

    @Override
    public TargetTypeCode type() {
        return TargetTypeCode.ATTRIBUTE_VALUE;
    }

    @Override
    protected boolean matchesVariant(ItemVariant variant, Set<Long> targetReferenceIds) {
        return variant.hasAnyAttributeValueId(targetReferenceIds);
    }

}
