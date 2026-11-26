package com.sashia.ecommerce.promotion.buyxgety;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.buyxgety.dto.BuyXGetYRequest;
import com.sashia.ecommerce.promotion.buyxgety.dto.BuyXGetYResponse;

public final class BuyXGetYMapper {

    private BuyXGetYMapper() {
    }

    public static BuyXGetYResponse toResponse(BuyXGetY buyXGetY) {
        if (buyXGetY == null) {
            return null;
        }
        return new BuyXGetYResponse(
                buyXGetY.getId(),
                buyXGetY.getBuyQuantity(),
                buyXGetY.getRewardQuantity(),
                buyXGetY.isFree()
        );
    }

    public static BuyXGetY toEntity(BuyXGetYRequest request, Promotion promotion) {
        BuyXGetY buyXGetY = new BuyXGetY();
        buyXGetY.setPromotion(promotion);
        buyXGetY.setBuyQuantity(request.buyQuantity());
        buyXGetY.setRewardQuantity(request.rewardQuantity());
        buyXGetY.setFree(request.free() != null ? request.free() : false);
        return buyXGetY;
    }

    public static void update(BuyXGetY buyXGetY, BuyXGetYRequest request) {
        buyXGetY.setBuyQuantity(request.buyQuantity());
        buyXGetY.setRewardQuantity(request.rewardQuantity());
        buyXGetY.setFree(request.free() != null ? request.free() : false);
    }

}
