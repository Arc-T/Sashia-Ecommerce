package com.sashia.ecommerce.identity.authentication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OtpVerifyRequest(
        @NotBlank(message = "{auth.otp.identifier.required}")
        String identifier,
        @NotBlank(message = "{auth.otp.code.required}")
        String code,
        @NotNull(message = "{auth.otp.channel.required}")
        LoginType channel,
        boolean rememberMe
) {
}
