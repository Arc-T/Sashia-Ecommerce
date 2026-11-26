package com.sashia.ecommerce.notification.sms.internal;

import com.sashia.ecommerce.notification.sms.status.SmsStatus;
import com.sashia.ecommerce.notification.sms.status.SmsStatusCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface SmsStatusRepository extends JpaRepository<SmsStatus, Long> {

    Optional<SmsStatus> findByCode(SmsStatusCode code);

}
