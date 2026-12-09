package com.sashia.ecommerce.identity.authentication.dto;

import com.sashia.ecommerce.identity.user.dto.GenderType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record RegisterRequest(
        @NotBlank(message = "{user.firstName.required}")
        @Size(max = 100, message = "{user.firstName.size}")
        String firstName,

        @NotBlank(message = "{user.lastName.required}")
        @Size(max = 100, message = "{user.lastName.size}")
        String lastName,

        @NotBlank(message = "{sms.phone.required}")
        @Pattern(regexp = "^(?:\\+98|0)?9\\d{9}$|^\\d{7,15}$", message = "{auth.otp.identifier.invalid}")
        String phone,

        @Nullable
        @Email(message = "{user.email.invalid}")
        @Size(max = 150, message = "{user.email.size}")
        String email,

        @NotBlank(message = "{password.required}")
        @Size(min = 8, max = 100, message = "{user.password.size}")
        String password,

        @NotNull(message = "{user.gender.required}")
        GenderType gender,

        boolean rememberMe
) {
}
