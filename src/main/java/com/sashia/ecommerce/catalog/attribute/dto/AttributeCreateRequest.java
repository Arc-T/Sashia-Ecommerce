package com.sashia.ecommerce.catalog.attribute.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record AttributeCreateRequest(
        @NotEmpty(message = "{attribute.name.required}")
        String name,
        @NotNull(message = "{category.id.required}")
        Long categoryId,
        @NotNull(message = "{attribute.type.required}")
        AttributeType type,
        @NotNull(message = "{attribute.isFilterable.required}")
        Boolean isFilterable,
        @Nullable
        Boolean isRequired,
        String description,
        List<AttributeValueRequest> values
) {
    public AttributeCreateRequest(
            String name,
            Long categoryId,
            AttributeType type,
            Boolean isFilterable,
            String description,
            List<AttributeValueRequest> values
    ) {
        this(name, categoryId, type, isFilterable, Boolean.FALSE, description, values);
    }
}
