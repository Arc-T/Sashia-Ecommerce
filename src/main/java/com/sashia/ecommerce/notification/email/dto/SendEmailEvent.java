package com.sashia.ecommerce.notification.email.dto;

import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record SendEmailEvent(
        @NonNull String to,
        @Nullable String templateName,
        @Nullable List<String> params,
        @Nullable String subject,
        @Nullable String body,
        @Nullable String html,
        @Nullable EmailGatewayType provider
) {
    public SendEmailEvent(String to, String templateName, List<String> params) {
        this(to, templateName, params, null, null, null, null);
    }

    public SendEmailEvent(String to, String templateName, List<String> params, @Nullable EmailGatewayType provider) {
        this(to, templateName, params, null, null, null, provider);
    }

    public SendEmailEvent(String to, String templateName, String... params) {
        this(to, templateName, params == null ? List.of() : List.of(params), null, null, null, null);
    }

    public static SendEmailEvent direct(String to, String subject, String body) {
        return new SendEmailEvent(to, null, null, subject, body, null, null);
    }

    public static SendEmailEvent direct(String to, String subject, String body, @Nullable String html) {
        return new SendEmailEvent(to, null, null, subject, body, html, null);
    }
}
