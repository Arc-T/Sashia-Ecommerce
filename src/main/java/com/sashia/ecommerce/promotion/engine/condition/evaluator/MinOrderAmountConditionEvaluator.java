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

import java.math.BigDecimal;
import java.util.List;

@Component
public class MinOrderAmountConditionEvaluator implements ConditionEvaluator {

    private static final Logger log = LoggerFactory.getLogger(MinOrderAmountConditionEvaluator.class);

    @Override
    public ConditionTypeCode type() {
        return ConditionTypeCode.MIN_ORDER_AMOUNT;
    }

    @Override
    public void evaluate(List<Condition> conditions, PromotionContext context) {
        BigDecimal total = calculateCartTotal(context);

        boolean allSatisfied = conditions.stream().allMatch(condition -> {
            if (condition.getConditionValue() == null || condition.getConditionValue().isBlank()) {
                return true;
            }
            BigDecimal threshold = new BigDecimal(condition.getConditionValue().trim());
            ConditionOperatorCode op = condition.getOperator() != null ? condition.getOperator().getCode() : ConditionOperatorCode.GTE;
            return matches(total, threshold, op);
        });

        if (!allSatisfied) {
            log.debug("Min order amount condition not satisfied. Cart total={}, conditions={}", total, conditions);
            context.getCandidates().clear();
        }
    }

    private BigDecimal calculateCartTotal(PromotionContext context) {
        var candidateItems = context.getCandidateItems(PromotableType.ITEM_VARIANT);
        if (candidateItems == null || candidateItems.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (Priceable priceable : candidateItems.values()) {
            if (priceable instanceof ItemVariant variant && variant.getUnitPrice() != null) {
                int qty = variant.getQuantity() != null ? variant.getQuantity() : 1;
                sum = sum.add(variant.getUnitPrice().multiply(BigDecimal.valueOf(qty)));
            }
        }
        return sum;
    }

    private boolean matches(BigDecimal val, BigDecimal threshold, ConditionOperatorCode op) {
        int cmp = val.compareTo(threshold);
        return switch (op) {
            case EQ -> cmp == 0;
            case NEQ -> cmp != 0;
            case GT -> cmp > 0;
            case GTE -> cmp >= 0;
            case LT -> cmp < 0;
            case LTE -> cmp <= 0;
            default -> cmp >= 0;
        };
    }

}
