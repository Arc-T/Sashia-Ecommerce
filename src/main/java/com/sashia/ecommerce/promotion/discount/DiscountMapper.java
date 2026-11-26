package com.sashia.ecommerce.promotion.discount;

import com.sashia.ecommerce.promotion.discount.dto.DiscountDTO;
import com.sashia.ecommerce.promotion.discount.dto.DiscountResponse;

public final class DiscountMapper {

    private DiscountMapper() {
    }

    public static DiscountResponse toResponse(Discount discount) {
        if (discount == null) {
            return null;
        }
        return new DiscountResponse(
                discount.getId(),
                discount.getAmount(),
                discount.getType() != null ? discount.getType().getCode() : null
        );
    }

    @Deprecated
    public static DiscountDTO toDTO(Discount discount) {
        return new DiscountDTO(
                discount.getAmount(),
                discount.getType().getCode()
        );
    }

}
