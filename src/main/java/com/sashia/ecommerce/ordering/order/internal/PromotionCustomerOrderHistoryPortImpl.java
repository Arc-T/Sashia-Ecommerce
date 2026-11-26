package com.sashia.ecommerce.ordering.order.internal;

import com.sashia.ecommerce.ordering.order.OrderRepository;
import com.sashia.ecommerce.promotion.port.PromotionCustomerOrderHistoryPort;
import org.springframework.stereotype.Component;

@Component
class PromotionCustomerOrderHistoryPortImpl implements PromotionCustomerOrderHistoryPort {

    private final OrderRepository orderRepository;

    PromotionCustomerOrderHistoryPortImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public long countOrders(Long userId) {
        return orderRepository.countByUserId(userId);
    }

    @Override
    public long countOrdersWithPromotion(Long userId, Long promotionId) {
        return orderRepository.countByUserIdAndPromotionId(userId, promotionId);
    }

}
