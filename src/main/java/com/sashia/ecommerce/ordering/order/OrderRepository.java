package com.sashia.ecommerce.ordering.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    @Query("""
            SELECT DISTINCT o FROM Order o
                   JOIN FETCH o.user
                   LEFT JOIN FETCH o.orderDetails od
                   LEFT JOIN FETCH od.itemVariant iv
                   LEFT JOIN FETCH iv.item
            WHERE o.id = :id
            """)
    Optional<Order> findByIdWithDetails(@Param("id") Long id);

    long countByUserId(Long userId);

    @Query("""
                SELECT COUNT(o) FROM Order o
                JOIN o.promotions p
                WHERE o.user.id = :userId AND p.id = :promotionId
            """)
    long countByUserIdAndPromotionId(@Param("userId") Long userId, @Param("promotionId") Long promotionId);

}
