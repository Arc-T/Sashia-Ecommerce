package com.sashia.ecommerce.identity.authentication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PasswordResetRequest(
        @NotBlank(message = "{auth.otp.identifier.required}")
        String identifier,

        @NotBlank(message = "{auth.otp.code.required}")
        @Size(min = 4, max = 12, message = "{auth.otp.code.invalid}")
        String code,

        @NotNull(message = "{auth.otp.channel.required}")
        LoginType channel,

        @NotBlank(message = "{password.required}")
        @Size(min = 8, max = 100, message = "{user.password.size}")
        String newPassword
) {
}
