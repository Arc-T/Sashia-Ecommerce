package com.sashia.ecommerce.notification.email;

import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "sashia.notification.email")
public record EmailProperties(
        @DefaultValue("SMTP") EmailGatewayType defaultProvider,
        @DefaultValue("noreply@atrastones.com") String from
) {
}
