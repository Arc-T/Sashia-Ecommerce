package com.sashia.ecommerce.promotion.target;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.target.dto.TargetDTO;
import com.sashia.ecommerce.promotion.target.dto.TargetRequest;
import com.sashia.ecommerce.promotion.target.dto.TargetResponse;

public final class TargetMapper {

    private TargetMapper() {
    }

    public static TargetDTO toDTO(Target target) {
        return new TargetDTO(
                target.getId()
        );
    }

    public static TargetResponse toResponse(Target target) {
        if (target == null) {
            return null;
        }
        return new TargetResponse(
                target.getId(),
                target.getReferenceId()
        );
    }

    public static Target toEntity(TargetRequest request, Promotion promotion) {
        Target target = new Target();
        target.setPromotion(promotion);
        target.setReferenceId(request.referenceId());
        return target;
    }

}
