package com.sashia.ecommerce.promotion.coupon.dto;

public record CouponValidateResponse(
        boolean valid,
        String code,
        Long promotionId,
        String promotionName,
        String message
) {
    public static CouponValidateResponse valid(String code, Long promotionId, String promotionName) {
        return new CouponValidateResponse(true, code, promotionId, promotionName, null);
    }

    public static CouponValidateResponse invalid(String code, String message) {
        return new CouponValidateResponse(false, code, null, null, message);
    }
}
