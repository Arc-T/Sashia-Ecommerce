package com.sashia.ecommerce.identity.user.dto;

import org.jspecify.annotations.Nullable;

public record UserUpdatedEvent(
        @Nullable String phone,
        @Nullable String email,
        @Nullable String previousPhone,
        @Nullable String previousEmail
) {
}
