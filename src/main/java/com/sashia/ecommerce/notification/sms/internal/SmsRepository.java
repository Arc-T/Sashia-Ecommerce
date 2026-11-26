package com.sashia.ecommerce.notification.sms.internal;

import com.sashia.ecommerce.notification.sms.Sms;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SmsRepository extends JpaRepository<Sms, Long>, JpaSpecificationExecutor<Sms> {

    @Query("""
            select s from Sms s
            left join fetch s.status
            left join fetch s.template
            """)
    List<Sms> findAllWithDetails();

}
