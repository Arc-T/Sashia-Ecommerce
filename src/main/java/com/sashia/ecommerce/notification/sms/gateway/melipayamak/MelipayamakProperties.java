package com.sashia.ecommerce.notification.sms.gateway.melipayamak;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "melipayamak")
public record MelipayamakProperties(
        @DefaultValue("test") String username,
        @DefaultValue("password") String password,
        @DefaultValue("taha") String from,
        @DefaultValue("https://rest.payamak-panel.com/api/SendSMS/SendSMS") String url
) {
}
