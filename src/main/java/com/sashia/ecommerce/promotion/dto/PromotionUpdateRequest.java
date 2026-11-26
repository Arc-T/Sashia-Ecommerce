package com.sashia.ecommerce.promotion.dto;

import com.sashia.ecommerce.promotion.buyxgety.dto.BuyXGetYRequest;
import com.sashia.ecommerce.promotion.condition.dto.ConditionRequest;
import com.sashia.ecommerce.promotion.discount.dto.DiscountRequest;
import com.sashia.ecommerce.promotion.scope.ScopeCode;
import com.sashia.ecommerce.promotion.target.dto.TargetRequest;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import com.sashia.ecommerce.promotion.type.TypeCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.List;

public record PromotionUpdateRequest(
        @NotBlank(message = "{promotion.name.required}")
        @Size(max = 255, message = "{promotion.name.size}")
        String name,

        @Nullable
        @Size(max = 1000, message = "{promotion.description.size}")
        String description,

        @NotNull(message = "{promotion.priority.required}")
        @Min(value = 0, message = "{promotion.priority.min}")
        Integer priority,

        @NotNull(message = "{promotion.active.required}")
        Boolean isActive,

        @NotNull(message = "{promotion.stackable.required}")
        Boolean isStackable,

        @NotNull(message = "{promotion.type.required}")
        TypeCode type,

        @NotNull(message = "{promotion.scope.required}")
        ScopeCode scope,

        @Nullable
        TargetTypeCode targetType,

        @NotNull(message = "{promotion.validFrom.required}")
        LocalDateTime validFrom,

        @NotNull(message = "{promotion.validUntil.required}")
        LocalDateTime validUntil,

        @Nullable
        @Valid
        DiscountRequest discount,

        @Nullable
        @Valid
        BuyXGetYRequest buyXGetY,

        @Nullable
        @Valid
        List<ConditionRequest> conditions,

        @Nullable
        @Valid
        List<TargetRequest> targets
) {
    public PromotionUpdateRequest(
            String name,
            String description,
            Integer priority,
            Boolean isActive,
            Boolean isStackable,
            TypeCode type,
            ScopeCode scope,
            TargetTypeCode targetType,
            LocalDateTime validFrom,
            LocalDateTime validUntil,
            DiscountRequest discount
    ) {
        this(name, description, priority, isActive, isStackable, type, scope, targetType, validFrom, validUntil, discount, null, null, null);
    }

    public PromotionUpdateRequest(
            String name,
            String description,
            Integer priority,
            Boolean isActive,
            Boolean isStackable,
            TypeCode type,
            ScopeCode scope,
            TargetTypeCode targetType,
            LocalDateTime validFrom,
            LocalDateTime validUntil,
            DiscountRequest discount,
            List<ConditionRequest> conditions,
            List<TargetRequest> targets
    ) {
        this(name, description, priority, isActive, isStackable, type, scope, targetType, validFrom, validUntil, discount, null, conditions, targets);
    }
}
