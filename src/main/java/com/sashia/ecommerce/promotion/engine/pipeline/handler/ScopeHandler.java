package com.sashia.ecommerce.promotion.engine.pipeline.handler;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.engine.dto.DeliveryPromotionRequest;
import com.sashia.ecommerce.promotion.engine.dto.ItemPromotionRequest;
import com.sashia.ecommerce.promotion.scope.ScopeCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Second stage of the promotion pipeline.
 *
 * <p>Validates that the promotion scope matches the incoming request context:
 * <ul>
 *     <li>CART: applies only to cart-level requests ({@link CartPromotionRequest}).</li>
 *     <li>PRODUCT: applies to catalog item requests ({@link ItemPromotionRequest}) and cart requests.</li>
 *     <li>SERVICE_OFFERING: applies to service delivery / offering requests.</li>
 *     <li>USER: applies across user-scoped contexts.</li>
 * </ul>
 */
@Component
@Order(value = 2)
public class ScopeHandler implements PromotionHandler {

    private static final Logger log = LoggerFactory.getLogger(ScopeHandler.class);

    @Override
    public PromotionHandlerResult handle(PromotionContext context) {
        Promotion promotion = context.getPromotion();
        if (promotion.getScope() == null || promotion.getScope().getCode() == null) {
            return PromotionHandlerResult.success();
        }

        ScopeCode scope = promotion.getScope().getCode();
        var request = context.getRequest();

        boolean eligible = switch (scope) {
            case CART -> request instanceof CartPromotionRequest;
            case PRODUCT -> request instanceof ItemPromotionRequest || request instanceof CartPromotionRequest;
            case SERVICE_OFFERING ->
                    request instanceof DeliveryPromotionRequest || request instanceof CartPromotionRequest;
            case USER -> true;
        };

        if (!eligible) {
            log.debug("Promotion scope {} is not applicable to request {}", scope, request.getClass().getSimpleName());
            return PromotionHandlerResult.failure("Scope mismatch");
        }

        return PromotionHandlerResult.success();
    }

}
