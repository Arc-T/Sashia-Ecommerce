package com.sashia.ecommerce.promotion.internal;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.dto.PromotionSearchRequest;
import com.sashia.ecommerce.promotion.scope.ScopeCode;
import com.sashia.ecommerce.promotion.type.TypeCode;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

class PromotionSpecification {

    private PromotionSpecification() {
    }

    public static Specification<Promotion> hasName(String name) {
        return (root, _, cb) -> {
            if (!StringUtils.hasText(name)) {
                return null;
            }
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    public static Specification<Promotion> hasActive(Boolean isActive) {
        return (root, _, cb) -> {
            if (isActive == null) {
                return null;
            }
            return cb.equal(root.get("isActive"), isActive);
        };
    }

    public static Specification<Promotion> hasType(TypeCode type) {
        return (root, _, cb) -> {
            if (type == null) {
                return null;
            }
            return cb.equal(root.get("type").get("code"), type);
        };
    }

    public static Specification<Promotion> hasScope(ScopeCode scope) {
        return (root, _, cb) -> {
            if (scope == null) {
                return null;
            }
            return cb.equal(root.get("scope").get("code"), scope);
        };
    }

    public static Specification<Promotion> toSpecification(PromotionSearchRequest search) {
        if (search == null) {
            return (root, _, cb) -> cb.conjunction();
        }
        Specification<Promotion> spec = (root, _, cb) -> cb.conjunction();
        if (StringUtils.hasText(search.name())) {
            spec = spec.and(hasName(search.name()));
        }
        if (search.isActive() != null) {
            spec = spec.and(hasActive(search.isActive()));
        }
        if (search.type() != null) {
            spec = spec.and(hasType(search.type()));
        }
        if (search.scope() != null) {
            spec = spec.and(hasScope(search.scope()));
        }
        return spec;
    }

}
