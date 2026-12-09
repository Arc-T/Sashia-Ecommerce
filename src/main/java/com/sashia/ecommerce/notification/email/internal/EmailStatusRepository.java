package com.sashia.ecommerce.notification.email.internal;

import com.sashia.ecommerce.notification.email.status.EmailStatus;
import com.sashia.ecommerce.notification.email.status.EmailStatusCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface EmailStatusRepository extends JpaRepository<EmailStatus, Long> {

    Optional<EmailStatus> findByCode(EmailStatusCode code);

}
