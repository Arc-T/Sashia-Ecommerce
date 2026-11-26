package com.sashia.ecommerce.promotion.engine.condition.evaluator;

import com.sashia.ecommerce.promotion.condition.Condition;
import com.sashia.ecommerce.promotion.condition.operator.ConditionOperatorCode;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;
import com.sashia.ecommerce.promotion.engine.condition.ConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.port.PromotionCustomerOrderHistoryPort;
import com.sashia.shared.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class FirstPurchaseConditionEvaluator implements ConditionEvaluator {

    private static final Logger log = LoggerFactory.getLogger(FirstPurchaseConditionEvaluator.class);

    private final Optional<PromotionCustomerOrderHistoryPort> orderHistoryPort;

    public FirstPurchaseConditionEvaluator(Optional<PromotionCustomerOrderHistoryPort> orderHistoryPort) {
        this.orderHistoryPort = orderHistoryPort;
    }

    @Override
    public ConditionTypeCode type() {
        return ConditionTypeCode.FIRST_PURCHASE;
    }

    @Override
    public void evaluate(List<Condition> conditions, PromotionContext context) {
        if (!SecurityUtils.isAuthenticated()) {
            log.debug("First purchase condition requires an authenticated user");
            context.getCandidates().clear();
            return;
        }

        Long userId = SecurityUtils.getCurrentUserId();
        long orderCount = orderHistoryPort.map(port -> port.countOrders(userId)).orElse(0L);
        boolean isFirstPurchase = orderCount == 0;

        boolean satisfied = conditions.stream().allMatch(condition -> {
            String raw = condition.getConditionValue();
            boolean expected = raw == null || raw.isBlank() || !"false".equalsIgnoreCase(raw.trim());
            if (condition.getOperator() != null && condition.getOperator().getCode() == ConditionOperatorCode.NEQ) {
                expected = !expected;
            }
            return isFirstPurchase == expected;
        });

        if (!satisfied) {
            log.debug("First purchase condition not satisfied for user {}. orderCount={}", userId, orderCount);
            context.getCandidates().clear();
        }
    }

}
