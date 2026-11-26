package com.sashia.ecommerce.promotion.coupon.internal;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.coupon.Coupon;
import com.sashia.ecommerce.promotion.coupon.dto.CouponCreateRequest;
import com.sashia.ecommerce.promotion.coupon.dto.CouponResponse;
import com.sashia.ecommerce.promotion.coupon.dto.CouponUpdateRequest;

final class CouponMapper {

    private CouponMapper() {
    }

    public static Coupon toEntity(CouponCreateRequest request, Promotion promotion) {
        Coupon coupon = new Coupon();
        coupon.setCode(request.code().trim().toUpperCase());
        coupon.setPromotion(promotion);
        coupon.setUsageLimit(request.usageLimit());
        coupon.setUsageLimitPerUser(request.usageLimitPerUser());
        coupon.setActive(request.isActive());
        coupon.setValidFrom(request.validFrom());
        coupon.setValidUntil(request.validUntil());
        return coupon;
    }

    public static CouponResponse toResponse(Coupon coupon) {
        if (coupon == null) {
            return null;
        }
        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getPromotion() != null ? coupon.getPromotion().getId() : null,
                coupon.getPromotion() != null ? coupon.getPromotion().getName() : null,
                coupon.getUsageLimit(),
                coupon.getUsageCount(),
                coupon.getUsageLimitPerUser(),
                coupon.isActive(),
                coupon.getValidFrom(),
                coupon.getValidUntil(),
                coupon.getCreatedAt(),
                coupon.getUpdatedAt()
        );
    }

    public static void update(Coupon coupon, CouponUpdateRequest request) {
        coupon.setCode(request.code().trim().toUpperCase());
        coupon.setUsageLimit(request.usageLimit());
        coupon.setUsageLimitPerUser(request.usageLimitPerUser());
        coupon.setActive(request.isActive());
        coupon.setValidFrom(request.validFrom());
        coupon.setValidUntil(request.validUntil());
    }

}
