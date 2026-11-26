package com.sashia.ecommerce.promotion.engine.condition.evaluator;

import com.sashia.ecommerce.promotion.condition.Condition;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;
import com.sashia.ecommerce.promotion.engine.condition.ConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.shared.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class CustomerSegmentConditionEvaluator implements ConditionEvaluator {

    private static final Logger log = LoggerFactory.getLogger(CustomerSegmentConditionEvaluator.class);

    @Override
    public ConditionTypeCode type() {
        return ConditionTypeCode.CUSTOMER_SEGMENT;
    }

    @Override
    public void evaluate(List<Condition> conditions, PromotionContext context) {
        if (!SecurityUtils.isAuthenticated()) {
            log.debug("Customer segment condition requires an authenticated user");
            context.getCandidates().clear();
            return;
        }

        Set<String> userSegments = new HashSet<>();
        String vipGroup = SecurityUtils.getCurrentUserVipGroup();
        if (vipGroup != null && !vipGroup.isBlank()) {
            userSegments.add(vipGroup.trim().toUpperCase());
        }
        for (GrantedAuthority authority : SecurityUtils.getAuthorities()) {
            if (authority.getAuthority() != null && !authority.getAuthority().isBlank()) {
                userSegments.add(authority.getAuthority().trim().toUpperCase());
            }
        }

        if (!ConditionStringMatcher.matchesAllConditions(conditions, userSegments)) {
            log.debug("Customer segment condition not satisfied. userSegments={}", userSegments);
            context.getCandidates().clear();
        }
    }

}
