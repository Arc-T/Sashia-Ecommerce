package com.sashia.ecommerce.notification.sms.gateway.dto;

public record SmsSendResult(
        boolean successful,
        String messageId,
        String rawResponse,
        String errorMessage
) {
    public static SmsSendResult success(String messageId, String rawResponse) {
        return new SmsSendResult(true, messageId, rawResponse, null);
    }

    public static SmsSendResult failure(String rawResponse, String errorMessage) {
        return new SmsSendResult(false, null, rawResponse, errorMessage);
    }
}
