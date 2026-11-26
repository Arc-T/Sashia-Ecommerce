package com.sashia.ecommerce.shop.member;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShopMemberRepository extends JpaRepository<ShopMember, Long> {

    @Query("""
            SELECT sm FROM ShopMember sm
            JOIN FETCH sm.shop
            JOIN FETCH sm.user
            WHERE sm.shop.id = :shopId
            """)
    List<ShopMember> findAllByShopId(@Param("shopId") Long shopId);

    Optional<ShopMember> findByShopIdAndUserId(Long shopId, Long userId);

    boolean existsByShopIdAndUserId(Long shopId, Long userId);

}
