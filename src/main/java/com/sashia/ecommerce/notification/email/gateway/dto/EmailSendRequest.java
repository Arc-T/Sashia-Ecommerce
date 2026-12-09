package com.sashia.ecommerce.notification.email.gateway.dto;

import org.jspecify.annotations.Nullable;

public record EmailSendRequest(
        String from,
        String to,
        String subject,
        @Nullable String body,
        @Nullable String html
) {
    public EmailSendRequest(String from, String to, String subject, String body) {
        this(from, to, subject, body, null);
    }
}
