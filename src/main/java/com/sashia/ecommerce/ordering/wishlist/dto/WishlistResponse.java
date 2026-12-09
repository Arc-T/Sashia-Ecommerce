package com.sashia.ecommerce.ordering.wishlist.dto;

import java.time.LocalDateTime;

public record WishlistResponse(
        Long id,
        Long productId,
        String productTitle,
        LocalDateTime createdAt
) {
}
