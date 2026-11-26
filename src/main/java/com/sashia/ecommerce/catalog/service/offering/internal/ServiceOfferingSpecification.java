package com.sashia.ecommerce.catalog.service.offering.internal;

import com.sashia.ecommerce.catalog.item.internal.ServiceOfferingSearchRequest;
import com.sashia.ecommerce.catalog.service.offering.ServiceOffering;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

final class ServiceOfferingSpecification {

    private ServiceOfferingSpecification() {
    }

    static Specification<ServiceOffering> bySearch(ServiceOfferingSearchRequest search) {
        return Specification
                .where(hasName(search != null ? search.getName() : null))
                .and(hasCategory(search != null ? search.getCategoryId() : null));
    }

    private static Specification<ServiceOffering> hasName(String name) {
        return (root, _, cb) ->
                StringUtils.hasText(name)
                        ? cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%")
                        : null;
    }

    private static Specification<ServiceOffering> hasCategory(Long categoryId) {
        return (root, _, cb) ->
                categoryId == null
                        ? null
                        : cb.equal(root.get("item").get("category").get("id"), categoryId);
    }

}
