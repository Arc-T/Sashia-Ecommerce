package com.sashia.ecommerce.promotion.engine.pipeline.handler;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.type.TypeCode;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * First stage of the promotion pipeline.
 *
 * <p>Verifies that the promotion is currently eligible for evaluation.
 *
 * <p>A promotion is considered active when:
 * <ul>
 *     <li>It is enabled.</li>
 *     <li>It has not expired.</li>
 *     <li>If it is a COUPON promotion, a valid matching coupon is present in the request.</li>
 * </ul>
 *
 * <p>If the promotion is inactive or expired, the pipeline is terminated
 * immediately and no further handlers are executed.
 */
@Component
@Order(value = 1)
public class ActivationHandler implements PromotionHandler {

    @Override
    public PromotionHandlerResult handle(PromotionContext context) {

        LocalDateTime now = LocalDateTime.now();
        Promotion promotion = context.getPromotion();

        boolean active = promotion.isActive()
                && (promotion.getValidFrom() == null || !promotion.getValidFrom().isAfter(now))
                && (promotion.getValidUntil() == null || !promotion.getValidUntil().isBefore(now));

        if (!active) {
            return PromotionHandlerResult.failure("Promotion is not active");
        }

        if (promotion.getType() != null && promotion.getType().getCode() == TypeCode.COUPON) {
            if (!(context.getRequest() instanceof CartPromotionRequest cartRequest)
                    || cartRequest.coupon() == null
                    || cartRequest.coupon().getPromotion() == null
                    || !cartRequest.coupon().getPromotion().getId().equals(promotion.getId())) {
                return PromotionHandlerResult.failure("Coupon required for this promotion");
            }
        }

        return PromotionHandlerResult.success();
    }

}
