package com.sashia.ecommerce.promotion.buyxgety.dto;

public record BuyXGetYResponse(
        Long id,
        Integer buyQuantity,
        Integer rewardQuantity,
        boolean free
) {
}
