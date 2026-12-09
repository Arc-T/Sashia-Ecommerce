package com.sashia.ecommerce.ordering.wishlist.internal;

import com.sashia.ecommerce.catalog.product.Product;
import com.sashia.ecommerce.catalog.product.ProductRepository;
import com.sashia.ecommerce.identity.user.UserService;
import com.sashia.ecommerce.ordering.wishlist.Wishlist;
import com.sashia.ecommerce.ordering.wishlist.WishlistService;
import com.sashia.ecommerce.ordering.wishlist.dto.WishlistResponse;
import com.sashia.shared.exception.ResourceNotFoundException;
import com.sashia.shared.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class WishlistServiceImpl implements WishlistService {

    private final UserService userService;
    private final ProductRepository productRepository;
    private final WishlistRepository wishlistRepository;

    @Override
    public List<WishlistResponse> readAllMine() {
        return wishlistRepository.findAllByUserIdWithProduct(SecurityUtils.getCurrentUserId()).stream()
                .map(WishlistMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public WishlistResponse add(Long productId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Wishlist existing = wishlistRepository.findByUserIdAndProductId(userId, productId).orElse(null);
        if (existing != null) {
            return WishlistMapper.toResponse(existing);
        }

        Product product = productRepository.findByIdWithItem(productId)
                .orElseThrow(() -> new ResourceNotFoundException("product.not.found"));

        Wishlist wishlist = new Wishlist();
        wishlist.setUser(userService.getReference(userId));
        wishlist.setProduct(product);
        return WishlistMapper.toResponse(wishlistRepository.save(wishlist));
    }

    @Override
    @Transactional
    public void remove(Long productId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Wishlist entry = wishlistRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("wishlist.not.found"));
        wishlistRepository.delete(entry);
    }

}
