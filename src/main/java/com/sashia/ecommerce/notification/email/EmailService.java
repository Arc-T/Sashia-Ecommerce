package com.sashia.ecommerce.notification.email;

import com.sashia.ecommerce.notification.email.dto.SendEmailEvent;

/**
 * Application service for sending outbound emails through the configured provider.
 */
public interface EmailService {

    /**
     * Dispatch an email through the resolved gateway provider.
     */
    void send(SendEmailEvent event);

}
