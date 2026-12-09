package com.sashia.ecommerce.notification.email.template.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record EmailTemplateUpdateRequest(
        @NotBlank(message = "{email.template.subject.required}")
        @Size(max = 500, message = "{email.template.subject.size}")
        String subject,

        @NotBlank(message = "{email.template.body.required}")
        String body,

        @Nullable String html
) {
}
