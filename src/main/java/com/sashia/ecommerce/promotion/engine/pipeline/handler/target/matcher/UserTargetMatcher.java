package com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher;

import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.PromotionTargetMatcher;
import com.sashia.ecommerce.promotion.target.Target;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import com.sashia.shared.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserTargetMatcher implements PromotionTargetMatcher {

    private static final Logger log = LoggerFactory.getLogger(UserTargetMatcher.class);

    @Override
    public TargetTypeCode type() {
        return TargetTypeCode.USER;
    }

    @Override
    public void match(Set<Target> targets, PromotionContext context) {
        Set<Long> allowedUserIds = targets.stream()
                .map(Target::getReferenceId)
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());

        if (allowedUserIds.isEmpty()) {
            return;
        }

        if (!SecurityUtils.isAuthenticated()) {
            log.debug("Target requires specific users {} but current request is unauthenticated", allowedUserIds);
            context.getCandidates().clear();
            return;
        }

        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!allowedUserIds.contains(currentUserId)) {
            log.debug("User {} is not in allowed target users {}", currentUserId, allowedUserIds);
            context.getCandidates().clear();
        }
    }

}
