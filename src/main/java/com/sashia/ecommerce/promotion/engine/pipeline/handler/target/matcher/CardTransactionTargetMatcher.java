package com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher;

import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import org.springframework.stereotype.Component;

@Component
public class CardTransactionTargetMatcher extends AbstractRequestTargetMatcher {

    @Override
    public TargetTypeCode type() {
        return TargetTypeCode.CARD_TRANSACTION;
    }

    @Override
    protected boolean matchesCartRequest(CartPromotionRequest request) {
        if (request.paymentMethod() == null) {
            return false;
        }
        String normalized = request.paymentMethod().trim();
        return "CARD".equalsIgnoreCase(normalized) || "CARD_TRANSACTION".equalsIgnoreCase(normalized);
    }

}
