package com.sashia.ecommerce.notification.email.dto;

import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.status.EmailStatusCode;
import org.jspecify.annotations.Nullable;

public record EmailSearchRequest(
        @Nullable String recipient,
        @Nullable EmailStatusCode status,
        @Nullable EmailGatewayType provider,
        @Nullable String templateName
) {
}
