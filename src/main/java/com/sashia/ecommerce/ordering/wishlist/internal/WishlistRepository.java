package com.sashia.ecommerce.ordering.wishlist.internal;

import com.sashia.ecommerce.ordering.wishlist.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    @Query("""
            SELECT w FROM Wishlist w
                   JOIN FETCH w.product p
                   LEFT JOIN FETCH p.item
            WHERE w.user.id = :userId
            ORDER BY w.createdAt DESC
            """)
    List<Wishlist> findAllByUserIdWithProduct(@Param("userId") Long userId);

    Optional<Wishlist> findByUserIdAndProductId(Long userId, Long productId);

    void deleteByUserIdAndProductId(Long userId, Long productId);

}
