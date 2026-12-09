package com.sashia.ecommerce.ordering.cart.internal;

import com.sashia.ecommerce.ordering.cart.Cart;
import com.sashia.ecommerce.ordering.cart.CartItem;
import com.sashia.ecommerce.ordering.cart.dto.CartItemResponse;
import com.sashia.ecommerce.ordering.cart.dto.CartResponse;

import java.util.Comparator;
import java.util.List;

final class CartMapper {

    private CartMapper() {
    }

    static CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .sorted(Comparator.comparing(CartItem::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(CartMapper::toItemResponse)
                .toList();
        return new CartResponse(cart.getId(), items, cart.getCreatedAt(), cart.getUpdatedAt());
    }

    static CartItemResponse toItemResponse(CartItem item) {
        return new CartItemResponse(
                item.getId(),
                item.getItemType(),
                item.getItemId(),
                item.getQuantity(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }

}
