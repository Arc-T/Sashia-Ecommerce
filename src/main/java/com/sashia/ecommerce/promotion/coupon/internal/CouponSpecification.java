package com.sashia.ecommerce.promotion.coupon.internal;

import com.sashia.ecommerce.promotion.coupon.Coupon;
import com.sashia.ecommerce.promotion.coupon.dto.CouponSearchRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

class CouponSpecification {

    private CouponSpecification() {
    }

    public static Specification<Coupon> hasCode(String code) {
        return (root, _, cb) -> {
            if (!StringUtils.hasText(code)) {
                return null;
            }
            return cb.like(cb.lower(root.get("code")), "%" + code.toLowerCase() + "%");
        };
    }

    public static Specification<Coupon> hasPromotionId(Long promotionId) {
        return (root, _, cb) -> {
            if (promotionId == null) {
                return null;
            }
            return cb.equal(root.get("promotion").get("id"), promotionId);
        };
    }

    public static Specification<Coupon> hasActive(Boolean isActive) {
        return (root, _, cb) -> {
            if (isActive == null) {
                return null;
            }
            return cb.equal(root.get("isActive"), isActive);
        };
    }

    public static Specification<Coupon> toSpecification(CouponSearchRequest search) {
        if (search == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        Specification<Coupon> spec = (root, query, cb) -> cb.conjunction();
        if (StringUtils.hasText(search.code())) {
            spec = spec.and(hasCode(search.code()));
        }
        if (search.promotionId() != null) {
            spec = spec.and(hasPromotionId(search.promotionId()));
        }
        if (search.isActive() != null) {
            spec = spec.and(hasActive(search.isActive()));
        }
        return spec;
    }

}
