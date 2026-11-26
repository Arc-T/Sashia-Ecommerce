package com.sashia.ecommerce.notification.sms.dto;

import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayType;
import com.sashia.ecommerce.notification.sms.status.SmsStatusCode;

import java.time.LocalDateTime;

public record SmsResponse(
        Long id,
        String phone,
        SmsGatewayType provider,
        String text,
        SmsStatusCode status,
        String statusDescription,
        String templateName,
        String response,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
