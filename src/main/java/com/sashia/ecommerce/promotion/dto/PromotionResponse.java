package com.sashia.ecommerce.promotion.dto;

import com.sashia.ecommerce.promotion.buyxgety.dto.BuyXGetYResponse;
import com.sashia.ecommerce.promotion.condition.dto.ConditionResponse;
import com.sashia.ecommerce.promotion.discount.dto.DiscountResponse;
import com.sashia.ecommerce.promotion.scope.ScopeCode;
import com.sashia.ecommerce.promotion.target.dto.TargetResponse;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import com.sashia.ecommerce.promotion.type.TypeCode;

import java.time.LocalDateTime;
import java.util.List;

public record PromotionResponse(
        Long id,
        String name,
        String description,
        Integer priority,
        Boolean isActive,
        Boolean isStackable,
        TypeCode type,
        ScopeCode scope,
        TargetTypeCode targetType,
        DiscountResponse discount,
        BuyXGetYResponse buyXGetY,
        LocalDateTime validFrom,
        LocalDateTime validUntil,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<ConditionResponse> conditions,
        List<TargetResponse> targets
) {
    public PromotionResponse(
            Long id,
            String name,
            String description,
            Integer priority,
            Boolean isActive,
            Boolean isStackable,
            TypeCode type,
            ScopeCode scope,
            TargetTypeCode targetType,
            DiscountResponse discount,
            LocalDateTime validFrom,
            LocalDateTime validUntil,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this(id, name, description, priority, isActive, isStackable, type, scope, targetType, discount, null, validFrom, validUntil, createdAt, updatedAt, List.of(), List.of());
    }

    public PromotionResponse(
            Long id,
            String name,
            String description,
            Integer priority,
            Boolean isActive,
            Boolean isStackable,
            TypeCode type,
            ScopeCode scope,
            TargetTypeCode targetType,
            DiscountResponse discount,
            LocalDateTime validFrom,
            LocalDateTime validUntil,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            List<ConditionResponse> conditions,
            List<TargetResponse> targets
    ) {
        this(id, name, description, priority, isActive, isStackable, type, scope, targetType, discount, null, validFrom, validUntil, createdAt, updatedAt, conditions, targets);
    }
}
