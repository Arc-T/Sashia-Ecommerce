package com.sashia.ecommerce.notification.sms.dto;

import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayType;
import com.sashia.ecommerce.notification.sms.status.SmsStatusCode;
import org.jspecify.annotations.Nullable;

public record SmsSearchRequest(
        @Nullable String phone,
        @Nullable SmsStatusCode status,
        @Nullable SmsGatewayType provider,
        @Nullable String templateName
) {
}
