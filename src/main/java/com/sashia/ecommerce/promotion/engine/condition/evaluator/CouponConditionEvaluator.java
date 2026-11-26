package com.sashia.ecommerce.promotion.engine.condition.evaluator;

import com.sashia.ecommerce.promotion.condition.Condition;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;
import com.sashia.ecommerce.promotion.coupon.Coupon;
import com.sashia.ecommerce.promotion.engine.condition.ConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CouponConditionEvaluator implements ConditionEvaluator {

    private static final Logger log = LoggerFactory.getLogger(CouponConditionEvaluator.class);

    @Override
    public ConditionTypeCode type() {
        return ConditionTypeCode.COUPON;
    }

    @Override
    public void evaluate(List<Condition> conditions, PromotionContext context) {
        if (!(context.getRequest() instanceof CartPromotionRequest cartRequest) || cartRequest.coupon() == null) {
            log.debug("No coupon present in request, clearing candidates");
            context.getCandidates().clear();
            return;
        }

        Coupon coupon = cartRequest.coupon();
        boolean matched = conditions.stream().anyMatch(condition ->
                condition.getConditionValue() == null
                        || condition.getConditionValue().equalsIgnoreCase(coupon.getCode())
        );

        if (!matched) {
            log.debug("Coupon code {} did not match required conditions", coupon.getCode());
            context.getCandidates().clear();
        }
    }

}
