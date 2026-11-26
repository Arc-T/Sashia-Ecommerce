package com.sashia.ecommerce.promotion.engine.pipeline.handler;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.PromotionTargetMatcher;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.PromotionTargetMatcherFactory;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

/**
 * Resolves and evaluates the promotion targets against the current request.
 *
 * <p>Each promotion defines a single target type (for example CATEGORY,
 * TAG, USER, ATTRIBUTE or channel types). The corresponding
 * {@link PromotionTargetMatcher} determines whether the promotion applies and
 * resolves the affected items.
 *
 * <p>Multiple target values are evaluated using OR semantics inside the matcher.
 *
 * <p>If no target matches, the promotion pipeline is terminated and the
 * promotion is not evaluated further.
 */
@Component
@Order(value = 3)
public class TargetHandler implements PromotionHandler {

    private static final Logger log = LoggerFactory.getLogger(TargetHandler.class);
    private static final Set<TargetTypeCode> CHANNEL_TARGET_TYPES = EnumSet.of(
            TargetTypeCode.MOBILE,
            TargetTypeCode.WEB,
            TargetTypeCode.IN_PERSON,
            TargetTypeCode.CARD_TRANSACTION
    );

    private final PromotionTargetMatcherFactory matcherFactory;

    public TargetHandler(PromotionTargetMatcherFactory matcherFactory) {
        this.matcherFactory = matcherFactory;
    }

    @Override
    public PromotionHandlerResult handle(PromotionContext context) {

        Promotion promotion = context.getPromotion();
        if (promotion.getTargetType() == null || promotion.getTargetType().getCode() == null) {
            return PromotionHandlerResult.success();
        }

        TargetTypeCode targetTypeCode = promotion.getTargetType().getCode();
        boolean shouldEvaluate = !promotion.getTargets().isEmpty() || CHANNEL_TARGET_TYPES.contains(targetTypeCode);

        if (shouldEvaluate) {
            PromotionTargetMatcher matcher = matcherFactory.get(targetTypeCode);
            matcher.match(promotion.getTargets(), context);

            log.debug("All candidates in TargetHandler: {}", context.getCandidates().entrySet());

            if (context.isCandidatesEmpty()) {
                return PromotionHandlerResult.failure("Target not applicable");
            }
        }

        return PromotionHandlerResult.success();
    }

}
