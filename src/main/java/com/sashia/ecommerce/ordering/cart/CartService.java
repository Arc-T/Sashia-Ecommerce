package com.sashia.ecommerce.ordering.cart;

import com.sashia.ecommerce.ordering.cart.dto.CartItemRequest;
import com.sashia.ecommerce.ordering.cart.dto.CartResponse;

/**
 * Application service for managing the authenticated user's shopping cart.
 */
public interface CartService {

    /**
     * Read (or lazily create) the currently authenticated user's cart.
     */
    CartResponse readMine();

    /**
     * Add an item to the authenticated user's cart or increment its quantity if already present.
     */
    CartResponse addItem(CartItemRequest request);

    /**
     * Update the quantity of an existing cart item owned by the authenticated user.
     */
    CartResponse updateItemQuantity(Long cartItemId, Integer quantity);

    /**
     * Remove a single item from the authenticated user's cart.
     */
    void removeItem(Long cartItemId);

    /**
     * Remove all items from the authenticated user's cart.
     */
    void clear();

}
