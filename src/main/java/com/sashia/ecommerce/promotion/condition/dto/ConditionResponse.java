package com.sashia.ecommerce.promotion.condition.dto;

import com.sashia.ecommerce.promotion.condition.operator.ConditionOperatorCode;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;

public record ConditionResponse(
        Long id,
        ConditionTypeCode type,
        ConditionOperatorCode operator,
        String value
) {
}
