package com.sashia.ecommerce.promotion.condition.dto;

import com.sashia.ecommerce.promotion.condition.operator.ConditionOperatorCode;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record ConditionRequest(
        @NotNull(message = "{condition.type.required}")
        ConditionTypeCode type,

        @Nullable
        ConditionOperatorCode operator,

        @Nullable
        @Size(max = 255, message = "{condition.value.size}")
        String value
) {
}
