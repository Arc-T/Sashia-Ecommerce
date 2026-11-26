package com.sashia.ecommerce.notification.email.gateway.dto;

import org.jspecify.annotations.Nullable;

public record EmailSendResult(
        boolean successful,
        @Nullable String messageId,
        @Nullable String errorMessage
) {
    public static EmailSendResult success(String messageId) {
        return new EmailSendResult(true, messageId, null);
    }

    public static EmailSendResult failure(String errorMessage) {
        return new EmailSendResult(false, null, errorMessage);
    }
}
