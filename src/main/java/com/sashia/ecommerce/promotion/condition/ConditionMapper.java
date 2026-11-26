package com.sashia.ecommerce.promotion.condition;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.condition.dto.ConditionDTO;
import com.sashia.ecommerce.promotion.condition.dto.ConditionRequest;
import com.sashia.ecommerce.promotion.condition.dto.ConditionResponse;
import com.sashia.ecommerce.promotion.condition.operator.ConditionOperator;
import com.sashia.ecommerce.promotion.condition.type.ConditionType;

public final class ConditionMapper {

    private ConditionMapper() {
    }

    public static ConditionDTO toDTO(Condition condition) {
        return new ConditionDTO(
                condition.getConditionType().getCode(),
                condition.getConditionValue()
        );
    }

    public static ConditionResponse toResponse(Condition condition) {
        if (condition == null) {
            return null;
        }
        return new ConditionResponse(
                condition.getId(),
                condition.getConditionType() != null ? condition.getConditionType().getCode() : null,
                condition.getOperator() != null ? condition.getOperator().getCode() : null,
                condition.getConditionValue()
        );
    }

    public static Condition toEntity(ConditionRequest request, Promotion promotion, ConditionType conditionType, ConditionOperator operator) {
        Condition condition = new Condition();
        condition.setPromotion(promotion);
        condition.setConditionType(conditionType);
        condition.setOperator(operator);
        condition.setConditionValue(request.value());
        return condition;
    }

}
