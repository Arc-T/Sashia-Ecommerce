package com.sashia.ecommerce.catalog.service.offering.dto;

import java.math.BigDecimal;

public record ServiceOfferingResponse(
        Long id,
        String name,
        BigDecimal cost,
        Long serviceGroupId,
        String description
) {
}
