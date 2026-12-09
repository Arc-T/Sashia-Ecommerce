package com.sashia.ecommerce.ordering.cart.internal;

import com.sashia.ecommerce.catalog.item.ItemRepository;
import com.sashia.ecommerce.identity.user.UserService;
import com.sashia.ecommerce.ordering.cart.Cart;
import com.sashia.ecommerce.ordering.cart.CartItem;
import com.sashia.ecommerce.ordering.cart.CartService;
import com.sashia.ecommerce.ordering.cart.dto.CartItemRequest;
import com.sashia.ecommerce.ordering.cart.dto.CartResponse;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.ResourceNotFoundException;
import com.sashia.shared.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class CartServiceImpl implements CartService {

    private final UserService userService;
    private final CartRepository cartRepository;
    private final ItemRepository itemRepository;

    @Override
    @Transactional
    public CartResponse readMine() {
        return CartMapper.toResponse(getOrCreateCart(SecurityUtils.getCurrentUserId()));
    }

    @Override
    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        if (!itemRepository.existsById(request.itemId())) {
            throw new ResourceNotFoundException("item.not.found");
        }

        Cart cart = getOrCreateCart(SecurityUtils.getCurrentUserId());
        CartItem existing = cart.getItems().stream()
                .filter(i -> Objects.equals(i.getItemId(), request.itemId()) && i.getItemType() == request.itemType())
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.quantity());
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setItemId(request.itemId());
            item.setItemType(request.itemType());
            item.setQuantity(request.quantity());
            cart.getItems().add(item);
        }

        return CartMapper.toResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse updateItemQuantity(Long cartItemId, Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new BusinessRuleException("checkout.item.variant.quantity.positive");
        }

        Cart cart = getOrCreateCart(SecurityUtils.getCurrentUserId());
        CartItem item = cart.getItems().stream()
                .filter(i -> Objects.equals(i.getId(), cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("cart.item.not.found"));

        item.setQuantity(quantity);
        return CartMapper.toResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public void removeItem(Long cartItemId) {
        Cart cart = getOrCreateCart(SecurityUtils.getCurrentUserId());
        boolean removed = cart.getItems().removeIf(i -> Objects.equals(i.getId(), cartItemId));
        if (!removed) {
            throw new ResourceNotFoundException("cart.item.not.found");
        }
        cartRepository.save(cart);
    }

    @Override
    @Transactional
    public void clear() {
        Cart cart = cartRepository.findByUserIdWithItems(SecurityUtils.getCurrentUserId()).orElse(null);
        if (cart != null) {
            cart.getItems().clear();
            cartRepository.save(cart);
        }
    }

    /* ********************************** HELPERS ************************************* */

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserIdWithItems(userId)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(userService.getReference(userId));
                    return cartRepository.save(cart);
                });
    }

}
