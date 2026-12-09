package com.sashia.ecommerce.ordering.wishlist;

import com.sashia.ecommerce.ordering.wishlist.dto.WishlistResponse;

import java.util.List;

/**
 * Application service for managing the authenticated user's product wishlist.
 */
public interface WishlistService {

    /**
     * List all products in the currently authenticated user's wishlist.
     */
    List<WishlistResponse> readAllMine();

    /**
     * Add a product to the authenticated user's wishlist (idempotent if already present).
     */
    WishlistResponse add(Long productId);

    /**
     * Remove a product from the authenticated user's wishlist.
     */
    void remove(Long productId);

}
