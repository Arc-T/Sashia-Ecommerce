package com.sashia.ecommerce.billing.invoice.internal;

import com.sashia.ecommerce.billing.invoice.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Query("""
            SELECT DISTINCT i FROM Invoice i
                   JOIN FETCH i.order o
                   JOIN FETCH o.user
                   LEFT JOIN FETCH i.items
                   LEFT JOIN FETCH i.charges
            WHERE i.id = :id
            """)
    Optional<Invoice> findByIdWithFullDetails(@Param("id") Long id);

    @Query("""
            SELECT DISTINCT i FROM Invoice i
                   JOIN FETCH i.order o
                   JOIN FETCH o.user
                   LEFT JOIN FETCH i.items
                   LEFT JOIN FETCH i.charges
            WHERE o.id = :orderId
            """)
    Optional<Invoice> findByOrderIdWithFullDetails(@Param("orderId") Long orderId);

}
