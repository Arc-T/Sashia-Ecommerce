package com.sashia.ecommerce.ordering.wishlist.internal;

import com.sashia.ecommerce.ordering.wishlist.Wishlist;
import com.sashia.ecommerce.ordering.wishlist.dto.WishlistResponse;

final class WishlistMapper {

    private WishlistMapper() {
    }

    static WishlistResponse toResponse(Wishlist wishlist) {
        String title = wishlist.getProduct() != null && wishlist.getProduct().getItem() != null
                ? wishlist.getProduct().getItem().getTitle()
                : null;
        return new WishlistResponse(
                wishlist.getId(),
                wishlist.getProduct() != null ? wishlist.getProduct().getId() : null,
                title,
                wishlist.getCreatedAt()
        );
    }

}
