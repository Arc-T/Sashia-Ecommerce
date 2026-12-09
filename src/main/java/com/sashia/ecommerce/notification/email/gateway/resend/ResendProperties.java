package com.sashia.ecommerce.notification.email.gateway.resend;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "sashia.notification.email.resend")
public record ResendProperties(
        @DefaultValue("") String apiKey,
        @DefaultValue("https://api.resend.com/emails") String url
) {
}
