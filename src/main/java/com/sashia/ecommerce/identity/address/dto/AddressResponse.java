package com.sashia.ecommerce.identity.address.dto;

import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

public record AddressResponse(
        Long id,
        String addressType,
        Long provinceId,
        @Nullable String provinceName,
        String addressLine,
        @Nullable String postalCode,
        @Nullable String latitude,
        @Nullable String longitude,
        @Nullable String description,
        LocalDateTime createdAt,
        @Nullable LocalDateTime updatedAt
) {
}
