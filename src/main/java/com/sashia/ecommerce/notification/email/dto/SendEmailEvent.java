package com.sashia.ecommerce.notification.email.dto;

import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record SendEmailEvent(
        @NonNull String to,
        @NonNull String subject,
        @NonNull String body,
        @Nullable EmailGatewayType provider
) {
    public SendEmailEvent(String to, String subject, String body) {
        this(to, subject, body, null);
    }
}
