package com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher;

import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import org.springframework.stereotype.Component;

@Component
public class MobileTargetMatcher extends AbstractRequestTargetMatcher {

    @Override
    public TargetTypeCode type() {
        return TargetTypeCode.MOBILE;
    }

    @Override
    protected boolean matchesCartRequest(CartPromotionRequest request) {
        return request.channel() != null && "MOBILE".equalsIgnoreCase(request.channel().trim());
    }

}
