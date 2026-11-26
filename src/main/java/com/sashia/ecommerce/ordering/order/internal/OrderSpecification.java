package com.sashia.ecommerce.ordering.order.internal;

import com.sashia.ecommerce.ordering.order.Order;
import com.sashia.ecommerce.ordering.order.dto.OrderSearchDTO;
import com.sashia.ecommerce.ordering.order.dto.OrderStatusType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

final class OrderSpecification {

    private OrderSpecification() {
    }

    static Specification<Order> bySearch(Long userId, OrderSearchDTO search) {
        return Specification
                .where(hasUserId(userId))
                .and(hasStatus(search != null ? search.status() : null))
                .and(hasOrderNumber(search != null ? search.orderNumber() : null));
    }

    private static Specification<Order> hasUserId(Long userId) {
        return (root, _, cb) ->
                userId == null
                        ? null
                        : cb.equal(root.get("user").get("id"), userId);
    }

    private static Specification<Order> hasStatus(OrderStatusType status) {
        return (root, _, cb) ->
                status == null
                        ? null
                        : cb.equal(root.get("status"), status);
    }

    private static Specification<Order> hasOrderNumber(String orderNumber) {
        return (root, _, cb) ->
                StringUtils.hasText(orderNumber)
                        ? cb.equal(cb.lower(root.get("orderNumber")), orderNumber.toLowerCase())
                        : null;
    }

}
