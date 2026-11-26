package com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher;

import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.PromotionTargetMatcher;
import com.sashia.ecommerce.promotion.target.Target;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

/**
 * Base target matcher for request-level channel and payment targets on {@link CartPromotionRequest}.
 */
abstract class AbstractRequestTargetMatcher implements PromotionTargetMatcher {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public void match(Set<Target> targets, PromotionContext context) {
        boolean matched = context.getRequest() instanceof CartPromotionRequest cartRequest
                && matchesCartRequest(cartRequest);

        if (!matched) {
            log.debug("Target {} did not match request {}", type(), context.getRequest());
            context.getCandidates().clear();
        }
    }

    protected abstract boolean matchesCartRequest(CartPromotionRequest request);

}
