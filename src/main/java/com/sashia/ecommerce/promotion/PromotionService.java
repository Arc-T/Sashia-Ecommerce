package com.sashia.ecommerce.promotion;

import com.sashia.ecommerce.promotion.dto.PromotionCreateRequest;
import com.sashia.ecommerce.promotion.dto.PromotionResponse;
import com.sashia.ecommerce.promotion.dto.PromotionSearchRequest;
import com.sashia.ecommerce.promotion.dto.PromotionUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for managing promotions, rules, targets, and conditions.
 */
public interface PromotionService {

    /**
     * Create a new promotion and return its generated identifier.
     */
    Long create(PromotionCreateRequest request);

    /**
     * Read a promotion by its identifier.
     */
    Optional<PromotionResponse> read(Long id);

    /**
     * Search promotions with pagination.
     */
    Page<PromotionResponse> readAll(PromotionSearchRequest search, Pageable pageable);

    /**
     * Update an existing promotion.
     */
    void update(Long id, PromotionUpdateRequest request);

    /**
     * Soft-delete a promotion by its identifier.
     */
    void delete(Long id);

}
