package com.sashia.ecommerce.identity.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record AddressUpdateRequest(
        @NotBlank(message = "{address.type.required}")
        String addressType,

        @NotNull(message = "{address.provinceId.required}")
        Long provinceId,

        @NotBlank(message = "{address.line.required}")
        @Size(max = 255, message = "{address.line.size}")
        String addressLine,

        @Nullable
        @Size(max = 20, message = "{address.postalCode.size}")
        String postalCode,

        @Nullable
        String latitude,

        @Nullable
        String longitude,

        @Nullable
        @Size(max = 255, message = "{address.description.size}")
        String description
) {
}
