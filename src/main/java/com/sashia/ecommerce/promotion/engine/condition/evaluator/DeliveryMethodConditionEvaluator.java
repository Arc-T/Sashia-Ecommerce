package com.sashia.ecommerce.promotion.engine.condition.evaluator;

import com.sashia.ecommerce.ordering.delivery.option.DeliveryOption;
import com.sashia.ecommerce.promotion.condition.Condition;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;
import com.sashia.ecommerce.promotion.engine.condition.ConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.engine.dto.DeliveryPromotionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DeliveryMethodConditionEvaluator implements ConditionEvaluator {

    private static final Logger log = LoggerFactory.getLogger(DeliveryMethodConditionEvaluator.class);

    @Override
    public ConditionTypeCode type() {
        return ConditionTypeCode.DELIVERY_METHOD;
    }

    @Override
    public void evaluate(List<Condition> conditions, PromotionContext context) {
        Set<String> allowedMethods = conditions.stream()
                .map(Condition::getConditionValue)
                .filter(v -> v != null && !v.isBlank())
                .map(String::trim)
                .map(String::toUpperCase)
                .collect(Collectors.toUnmodifiableSet());

        if (allowedMethods.isEmpty()) {
            return;
        }

        boolean matched = false;
        if (context.getRequest() instanceof CartPromotionRequest cartRequest) {
            DeliveryOption option = cartRequest.deliveryOption();
            if (option != null && option.getCode() != null) {
                matched = allowedMethods.contains(option.getCode().name().toUpperCase());
            }
        } else if (context.getRequest() instanceof DeliveryPromotionRequest deliveryRequest) {
            matched = deliveryRequest.deliveryOptions().stream()
                    .anyMatch(opt -> opt.getCode() != null && allowedMethods.contains(opt.getCode().name().toUpperCase()));
        }

        if (!matched) {
            log.debug("Delivery method condition not satisfied. Allowed={}, request={}", allowedMethods, context.getRequest());
            context.getCandidates().clear();
        }
    }

}
