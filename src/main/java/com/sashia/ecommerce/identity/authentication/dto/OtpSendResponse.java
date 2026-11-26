package com.sashia.ecommerce.identity.authentication.dto;

public record OtpSendResponse(
        LoginType channel,
        String destination,
        long expiresInSeconds,
        long resendAvailableInSeconds
) {
}
