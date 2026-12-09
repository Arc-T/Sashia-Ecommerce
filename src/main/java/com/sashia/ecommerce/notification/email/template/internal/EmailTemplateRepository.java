package com.sashia.ecommerce.notification.email.template.internal;

import com.sashia.ecommerce.notification.email.template.EmailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {

    Optional<EmailTemplate> findByName(String name);

    boolean existsByName(String name);

}
