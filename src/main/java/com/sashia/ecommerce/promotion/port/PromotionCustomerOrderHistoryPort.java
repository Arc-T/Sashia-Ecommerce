package com.sashia.ecommerce.promotion.port;

public interface PromotionCustomerOrderHistoryPort {

    long countOrders(Long userId);

    long countOrdersWithPromotion(Long userId, Long promotionId);

}
