package com.sashia.ecommerce.shop.member.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record ShopMemberCreateRequest(
        @NotNull(message = "{shop.member.userId.required}")
        Long userId,

        @Nullable
        @Size(max = 500, message = "{shop.member.description.size}")
        String description
) {
}
