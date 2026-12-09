package com.sashia.ecommerce.notification.email.dto;

import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.status.EmailStatusCode;

import java.time.LocalDateTime;

public record EmailResponse(
        Long id,
        String recipient,
        EmailGatewayType provider,
        String subject,
        String body,
        String html,
        EmailStatusCode status,
        String statusDescription,
        String templateName,
        String response,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
