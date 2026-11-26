package com.sashia.ecommerce.identity.authentication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OtpSendRequest(
        @NotBlank(message = "{auth.otp.identifier.required}")
        String identifier,
        @NotNull(message = "{auth.otp.channel.required}")
        LoginType channel
) {
}
