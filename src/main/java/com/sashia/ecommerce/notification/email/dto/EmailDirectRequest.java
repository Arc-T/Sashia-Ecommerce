package com.sashia.ecommerce.notification.email.dto;

import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record EmailDirectRequest(
        @NotBlank(message = "{email.address.required}")
        @Email(message = "{email.address.invalid}")
        String to,

        @Nullable String templateName,

        @Nullable List<String> params,

        @Nullable
        @Size(max = 500, message = "{email.subject.size}")
        String subject,

        @Nullable String body,

        @Nullable String html,

        @Nullable EmailGatewayType provider
) {
}
