package com.sashia.ecommerce.notification.email;

import com.sashia.ecommerce.notification.email.dto.EmailDirectRequest;
import com.sashia.ecommerce.notification.email.dto.EmailResponse;
import com.sashia.ecommerce.notification.email.dto.EmailSearchRequest;
import com.sashia.ecommerce.notification.email.dto.SendEmailEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for sending templated or direct emails and querying email delivery history.
 */
public interface EmailService {

    /**
     * Dispatch a templated or direct email event through the configured gateway provider and persist the log.
     */
    void send(SendEmailEvent event);

    /**
     * Send an email directly (by template name or explicit subject/content) and return the persisted log response.
     */
    EmailResponse sendDirect(EmailDirectRequest request);

    /**
     * Read an email log entry by its identifier.
     */
    Optional<EmailResponse> read(Long id);

    /**
     * Search email delivery logs with pagination.
     */
    Page<EmailResponse> readAll(Pageable pageable, EmailSearchRequest search);

}
