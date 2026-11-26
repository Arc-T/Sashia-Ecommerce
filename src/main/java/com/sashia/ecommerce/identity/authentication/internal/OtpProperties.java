package com.sashia.ecommerce.identity.authentication.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sashia.security.otp")
public record OtpProperties(
        int codeLength,
        long ttlSeconds,
        long resendCooldownSeconds,
        int maxAttempts,
        String pepper
) {
    public OtpProperties {
        if (codeLength < 4 || codeLength > 10) {
            codeLength = 6;
        }
        if (ttlSeconds <= 0) {
            ttlSeconds = 120L;
        }
        if (resendCooldownSeconds < 0) {
            resendCooldownSeconds = 60L;
        }
        if (maxAttempts <= 0) {
            maxAttempts = 5;
        }
        if (pepper == null) {
            pepper = "";
        }
    }
}
