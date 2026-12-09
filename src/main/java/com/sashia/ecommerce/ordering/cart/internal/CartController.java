package com.sashia.ecommerce.ordering.cart.internal;

import com.sashia.ecommerce.ordering.cart.CartService;
import com.sashia.ecommerce.ordering.cart.dto.CartItemRequest;
import com.sashia.ecommerce.ordering.cart.dto.CartResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/cart")
class CartController {

    private final CartService cartService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<CartResponse> readMine() {
        return ResponseEntity.ok(cartService.readMine());
    }

    @PostMapping("/items")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<CartResponse> addItem(@RequestBody @Valid CartItemRequest request) {
        return ResponseEntity.ok(cartService.addItem(request));
    }

    @PutMapping("/items/{cartItemId}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<CartResponse> updateQuantity(@PathVariable Long cartItemId, @RequestParam Integer quantity) {
        return ResponseEntity.ok(cartService.updateItemQuantity(cartItemId, quantity));
    }

    @DeleteMapping("/items/{cartItemId}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<Void> removeItem(@PathVariable Long cartItemId) {
        cartService.removeItem(cartItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<Void> clear() {
        cartService.clear();
        return ResponseEntity.noContent().build();
    }

}
