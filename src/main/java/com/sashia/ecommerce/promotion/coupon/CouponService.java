package com.sashia.ecommerce.promotion.coupon;

import com.sashia.ecommerce.promotion.coupon.dto.*;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for managing promotional coupons and enforcing usage limits.
 */
public interface CouponService {

    /**
     * Create a new coupon for an existing promotion and return its identifier.
     */
    Long create(CouponCreateRequest request);

    /**
     * Read a coupon by its identifier.
     */
    Optional<CouponResponse> read(Long id);

    /**
     * Search coupons with pagination.
     */
    Page<CouponResponse> readAll(CouponSearchRequest search, Pageable pageable);

    /**
     * Update an existing coupon.
     */
    void update(Long id, CouponUpdateRequest request);

    /**
     * Soft-delete a coupon by its identifier.
     */
    void delete(Long id);

    /**
     * Validate whether a coupon code is currently active, within date bounds, and below usage limits.
     */
    CouponValidateResponse validate(String code);

    /**
     * Resolve an active, usable {@link Coupon} entity or throw an exception if invalid/expired.
     */
    Coupon resolveUsableCoupon(String code);

    /**
     * Increment global coupon usage count without a per-user check.
     */
    void incrementUsage(Long couponId);

    /**
     * Atomically lock and consume one coupon usage, enforcing global and per-user limits.
     */
    void consumeUsage(Long couponId, @Nullable Long userId);

}
