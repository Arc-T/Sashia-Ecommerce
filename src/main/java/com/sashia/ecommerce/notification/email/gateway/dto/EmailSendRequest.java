package com.sashia.ecommerce.notification.email.gateway.dto;

public record EmailSendRequest(
        String from,
        String to,
        String subject,
        String body
) {
}
