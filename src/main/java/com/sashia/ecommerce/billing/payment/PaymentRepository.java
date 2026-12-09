package com.sashia.ecommerce.billing.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByAuthority(String authority);

    @Query("""
            SELECT p FROM Payment p
                   JOIN FETCH p.order o
                   JOIN FETCH o.user
            WHERE p.id = :id
            """)
    Optional<Payment> findByIdWithOrderAndUser(@Param("id") Long id);

    @Query("""
            SELECT p FROM Payment p
                   JOIN FETCH p.order o
                   JOIN FETCH o.user
            WHERE p.authority = :authority
            """)
    Optional<Payment> findByAuthorityWithOrder(@Param("authority") String authority);

    List<Payment> findByOrderId(Long orderId);

    @Query("""
            SELECT p FROM Payment p
                     WHERE p.order.id = :orderId
                           AND p.status = com.sashia.ecommerce.billing.payment.dto.PaymentStatus.PENDING
                     ORDER BY p.createdAt DESC
            """)
    List<Payment> findPendingByOrderId(Long orderId);

    boolean existsByAuthority(String authority);
}
