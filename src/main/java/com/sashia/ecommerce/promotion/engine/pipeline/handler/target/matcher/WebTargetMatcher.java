package com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher;

import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import org.springframework.stereotype.Component;

@Component
public class WebTargetMatcher extends AbstractRequestTargetMatcher {

    @Override
    public TargetTypeCode type() {
        return TargetTypeCode.WEB;
    }

    @Override
    protected boolean matchesCartRequest(CartPromotionRequest request) {
        return request.channel() != null && "WEB".equalsIgnoreCase(request.channel().trim());
    }

}
