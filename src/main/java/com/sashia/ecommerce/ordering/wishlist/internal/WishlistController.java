package com.sashia.ecommerce.ordering.wishlist.internal;

import com.sashia.ecommerce.ordering.wishlist.WishlistService;
import com.sashia.ecommerce.ordering.wishlist.dto.WishlistResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/wishlist")
class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<List<WishlistResponse>> readAllMine() {
        return ResponseEntity.ok(wishlistService.readAllMine());
    }

    @PostMapping("/{productId}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<WishlistResponse> add(@PathVariable Long productId) {
        return ResponseEntity.ok(wishlistService.add(productId));
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<Void> remove(@PathVariable Long productId) {
        wishlistService.remove(productId);
        return ResponseEntity.noContent().build();
    }

}
