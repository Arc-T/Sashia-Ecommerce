package com.sashia.ecommerce.promotion.engine.condition.evaluator;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.pricing.Priceable;
import com.sashia.ecommerce.promotion.condition.Condition;
import com.sashia.ecommerce.promotion.condition.operator.ConditionOperatorCode;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;
import com.sashia.ecommerce.promotion.engine.condition.ConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.context.PromotableType;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MinItemQuantityConditionEvaluator implements ConditionEvaluator {

    private static final Logger log = LoggerFactory.getLogger(MinItemQuantityConditionEvaluator.class);

    @Override
    public ConditionTypeCode type() {
        return ConditionTypeCode.MIN_ITEM_QUANTITY;
    }

    @Override
    public void evaluate(List<Condition> conditions, PromotionContext context) {
        int totalQuantity = calculateTotalQuantity(context);

        boolean allSatisfied = conditions.stream().allMatch(condition -> {
            if (condition.getConditionValue() == null || condition.getConditionValue().isBlank()) {
                return true;
            }
            int threshold = Integer.parseInt(condition.getConditionValue().trim());
            ConditionOperatorCode op = condition.getOperator() != null ? condition.getOperator().getCode() : ConditionOperatorCode.GTE;
            return matches(totalQuantity, threshold, op);
        });

        if (!allSatisfied) {
            log.debug("Min item quantity condition not satisfied. Total quantity={}, conditions={}", totalQuantity, conditions);
            context.getCandidates().clear();
        }
    }

    private int calculateTotalQuantity(PromotionContext context) {
        var candidateItems = context.getCandidateItems(PromotableType.ITEM_VARIANT);
        if (candidateItems == null || candidateItems.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (Priceable priceable : candidateItems.values()) {
            if (priceable instanceof ItemVariant variant) {
                sum += variant.getQuantity() != null ? variant.getQuantity() : 1;
            }
        }
        return sum;
    }

    private boolean matches(int val, int threshold, ConditionOperatorCode op) {
        return switch (op) {
            case EQ -> val == threshold;
            case NEQ -> val != threshold;
            case GT -> val > threshold;
            case GTE -> val >= threshold;
            case LT -> val < threshold;
            case LTE -> val <= threshold;
            default -> val >= threshold;
        };
    }

}
