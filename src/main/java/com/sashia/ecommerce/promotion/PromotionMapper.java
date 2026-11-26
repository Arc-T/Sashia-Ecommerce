package com.sashia.ecommerce.promotion;

import com.sashia.ecommerce.catalog.item.dto.AppliedPromotionResponse;
import com.sashia.ecommerce.promotion.buyxgety.BuyXGetYMapper;
import com.sashia.ecommerce.promotion.condition.ConditionMapper;
import com.sashia.ecommerce.promotion.condition.dto.ConditionResponse;
import com.sashia.ecommerce.promotion.discount.DiscountMapper;
import com.sashia.ecommerce.promotion.dto.PromotionCreateRequest;
import com.sashia.ecommerce.promotion.dto.PromotionResponse;
import com.sashia.ecommerce.promotion.dto.PromotionUpdateRequest;
import com.sashia.ecommerce.promotion.engine.dto.AppliedPromotion;
import com.sashia.ecommerce.promotion.scope.Scope;
import com.sashia.ecommerce.promotion.target.TargetMapper;
import com.sashia.ecommerce.promotion.target.dto.TargetResponse;
import com.sashia.ecommerce.promotion.target.type.TargetType;
import com.sashia.ecommerce.promotion.type.Type;

import java.util.List;

public final class PromotionMapper {

    private PromotionMapper() {
    }

    public static AppliedPromotionResponse toDTO(AppliedPromotion appliedPromotion) {
        return new AppliedPromotionResponse(
                appliedPromotion.promotion().getId(),
                appliedPromotion.promotion().getName(),
                appliedPromotion.promotion().getValidFrom(),
                appliedPromotion.promotion().getValidUntil(),
                appliedPromotion.promotion().getDescription(),
                appliedPromotion.discountAmount(),
                appliedPromotion.priceBefore(),
                appliedPromotion.priceAfter()
        );
    }

    public static Promotion toEntity(PromotionCreateRequest request, Type type, Scope scope, TargetType targetType) {
        Promotion promotion = new Promotion();
        promotion.setName(request.name());
        promotion.setDescription(request.description());
        promotion.setPriority(request.priority());
        promotion.setActive(request.isActive());
        promotion.setStackable(request.isStackable());
        promotion.setType(type);
        promotion.setScope(scope);
        promotion.setTargetType(targetType);
        promotion.setValidFrom(request.validFrom());
        promotion.setValidUntil(request.validUntil());
        return promotion;
    }

    public static PromotionResponse toResponse(Promotion promotion) {
        if (promotion == null) {
            return null;
        }
        List<ConditionResponse> conditions = promotion.getConditions() != null
                ? promotion.getConditions().stream().map(ConditionMapper::toResponse).toList()
                : List.of();
        List<TargetResponse> targets = promotion.getTargets() != null
                ? promotion.getTargets().stream().map(TargetMapper::toResponse).toList()
                : List.of();

        return new PromotionResponse(
                promotion.getId(),
                promotion.getName(),
                promotion.getDescription(),
                promotion.getPriority(),
                promotion.isActive(),
                promotion.isStackable(),
                promotion.getType() != null ? promotion.getType().getCode() : null,
                promotion.getScope() != null ? promotion.getScope().getCode() : null,
                promotion.getTargetType() != null ? promotion.getTargetType().getCode() : null,
                promotion.getDiscount() != null ? DiscountMapper.toResponse(promotion.getDiscount()) : null,
                promotion.getBuyXGetY() != null ? BuyXGetYMapper.toResponse(promotion.getBuyXGetY()) : null,
                promotion.getValidFrom(),
                promotion.getValidUntil(),
                promotion.getCreatedAt(),
                promotion.getUpdatedAt(),
                conditions,
                targets
        );
    }

    public static void update(Promotion promotion, PromotionUpdateRequest request, Type type, Scope scope, TargetType targetType) {
        promotion.setName(request.name());
        promotion.setDescription(request.description());
        promotion.setPriority(request.priority());
        promotion.setActive(request.isActive());
        promotion.setStackable(request.isStackable());
        promotion.setType(type);
        promotion.setScope(scope);
        promotion.setTargetType(targetType);
        promotion.setValidFrom(request.validFrom());
        promotion.setValidUntil(request.validUntil());
    }

}
