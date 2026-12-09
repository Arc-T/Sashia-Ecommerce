package com.sashia.ecommerce.notification.email.template.dto;

import java.time.LocalDateTime;

public record EmailTemplateResponse(
        Long id,
        String name,
        String subject,
        String body,
        String html,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
