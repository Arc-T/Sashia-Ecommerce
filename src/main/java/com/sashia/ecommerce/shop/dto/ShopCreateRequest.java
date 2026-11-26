package com.sashia.ecommerce.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

public record ShopCreateRequest(
        @NotBlank(message = "{shop.name.required}")
        String name,
        @NotBlank(message = "{shop.phone.required}")
        String phone,
        @NotNull(message = "{shop.addressId.required}")
        Long addressId,
        @NotBlank(message = "{shop.description.required}")
        String description,
        @Nullable
        ShopStatus status
) {
}
