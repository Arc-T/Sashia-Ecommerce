package com.sashia.ecommerce.promotion.dto;

import com.sashia.ecommerce.promotion.scope.ScopeCode;
import com.sashia.ecommerce.promotion.type.TypeCode;

public record PromotionSearchRequest(
        String name,
        Boolean isActive,
        TypeCode type,
        ScopeCode scope
) {
}
