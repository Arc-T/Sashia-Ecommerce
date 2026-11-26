package com.sashia.ecommerce.promotion.target.dto;

import jakarta.validation.constraints.NotNull;

public record TargetRequest(
        @NotNull(message = "{target.referenceId.required}")
        Long referenceId
) {
}
