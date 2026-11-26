package com.sashia.shared.common;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sashia.security.jwt")
public record JwtProperties(
        String secret,
        String issuer,
        String audience,
        long accessTokenTtlSeconds,
        long rememberMeTtlSeconds
) {
    public JwtProperties {
        if (issuer == null || issuer.isBlank()) {
            issuer = "https://sashia.dev";
        }
        if (audience == null || audience.isBlank()) {
            audience = "sashia-ecommerce";
        }
        if (accessTokenTtlSeconds <= 0) {
            accessTokenTtlSeconds = 3_600L;
        }
        if (rememberMeTtlSeconds <= 0) {
            rememberMeTtlSeconds = 2_592_000L;
        }
    }
}
