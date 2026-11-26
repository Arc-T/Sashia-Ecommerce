package com.sashia.ecommerce.promotion.dto;

import java.time.LocalDateTime;

public record PromotionDTO(
        Long id,
        String name,
        LocalDateTime validFrom,
        LocalDateTime validUntil,
        String description
) {
}
