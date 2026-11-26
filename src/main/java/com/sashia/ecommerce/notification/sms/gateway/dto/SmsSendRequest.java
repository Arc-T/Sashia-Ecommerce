package com.sashia.ecommerce.notification.sms.gateway.dto;

public record SmsSendRequest(
        String to,
        String text
) {
}
