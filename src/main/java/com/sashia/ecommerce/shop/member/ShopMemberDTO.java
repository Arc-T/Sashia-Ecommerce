package com.sashia.ecommerce.shop.member;

import java.time.LocalDateTime;

public record ShopMemberDTO(
        Long id,
        Long shopId,
        Long userId,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
