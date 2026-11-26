package com.sashia.ecommerce.ordering.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    long countByUserId(Long userId);

    @Query("""
                SELECT COUNT(o) FROM Order o
                JOIN o.promotions p
                WHERE o.user.id = :userId AND p.id = :promotionId
            """)
    long countByUserIdAndPromotionId(@Param("userId") Long userId, @Param("promotionId") Long promotionId);

}
