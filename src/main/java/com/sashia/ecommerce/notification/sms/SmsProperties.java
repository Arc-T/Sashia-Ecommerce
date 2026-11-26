package com.sashia.ecommerce.notification.sms;

import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayType;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "sashia.notification.sms")
public record SmsProperties(
        @DefaultValue("MELIPAYAMAK") SmsGatewayType defaultProvider
) {
}
