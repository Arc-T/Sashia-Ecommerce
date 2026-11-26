package com.sashia.ecommerce.promotion.buyxgety.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

public record BuyXGetYRequest(
        @NotNull(message = "{buyxgety.buyQuantity.required}")
        @Min(value = 1, message = "{buyxgety.buyQuantity.min}")
        Integer buyQuantity,

        @NotNull(message = "{buyxgety.rewardQuantity.required}")
        @Min(value = 1, message = "{buyxgety.rewardQuantity.min}")
        Integer rewardQuantity,

        @Nullable
        Boolean free
) {
}
