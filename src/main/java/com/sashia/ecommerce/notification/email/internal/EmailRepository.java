package com.sashia.ecommerce.notification.email.internal;

import com.sashia.ecommerce.notification.email.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EmailRepository extends JpaRepository<Email, Long>, JpaSpecificationExecutor<Email> {

    @Query("""
            select e from Email e
            left join fetch e.status
            left join fetch e.template
            where e.id = :id
            """)
    Optional<Email> findByIdWithDetails(Long id);

    @Query("""
            select e from Email e
            left join fetch e.status
            left join fetch e.template
            """)
    List<Email> findAllWithDetails();

}
