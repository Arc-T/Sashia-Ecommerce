package com.sashia.ecommerce.notification.email.template;

import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateCreateRequest;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateResponse;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for managing reusable email templates.
 */
public interface EmailTemplateService {

    /**
     * Create a new email template and return its generated identifier.
     */
    Long create(EmailTemplateCreateRequest request);

    /**
     * Read an email template by its identifier.
     */
    Optional<EmailTemplateResponse> read(Long id);

    /**
     * Read all email templates with pagination.
     */
    Page<EmailTemplateResponse> readAll(Pageable pageable);

    /**
     * Update an existing email template's subject and bodies.
     */
    void update(Long id, EmailTemplateUpdateRequest request);

    /**
     * Delete an email template by its identifier.
     */
    void delete(Long id);

    /**
     * Resolve an {@link EmailTemplate} entity by its unique template name.
     */
    Optional<EmailTemplate> findEntityByName(String name);

}
