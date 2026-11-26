package com.sashia.ecommerce.promotion.engine.condition.evaluator;

import com.sashia.ecommerce.promotion.condition.Condition;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;
import com.sashia.ecommerce.promotion.engine.condition.ConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class PaymentMethodConditionEvaluator implements ConditionEvaluator {

    private static final Logger log = LoggerFactory.getLogger(PaymentMethodConditionEvaluator.class);

    @Override
    public ConditionTypeCode type() {
        return ConditionTypeCode.PAYMENT_METHOD;
    }

    @Override
    public void evaluate(List<Condition> conditions, PromotionContext context) {
        String method = null;
        if (context.getRequest() instanceof CartPromotionRequest cartRequest) {
            method = cartRequest.paymentMethod();
        }

        Set<String> actualTokens = (method != null && !method.isBlank())
                ? Set.of(method.trim().toUpperCase())
                : Set.of();

        if (!ConditionStringMatcher.matchesAllConditions(conditions, actualTokens)) {
            log.debug("Payment method condition not satisfied. actualMethod={}, request={}", method, context.getRequest());
            context.getCandidates().clear();
        }
    }

}
