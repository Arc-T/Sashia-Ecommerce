package com.sashia.ecommerce.notification.sms.internal;

import com.sashia.ecommerce.notification.sms.template.SmsTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface SmsTemplateRepository extends JpaRepository<SmsTemplate, Long> {

    Optional<SmsTemplate> findByName(String name);

}
