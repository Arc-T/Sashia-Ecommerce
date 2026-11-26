package com.sashia.ecommerce.shop;

import com.sashia.ecommerce.shop.dto.ShopCreateRequest;
import com.sashia.ecommerce.shop.dto.ShopDTO;
import com.sashia.ecommerce.shop.dto.ShopUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for managing shops.
 */
public interface ShopService {

    /**
     * Create a new shop and return its generated identifier.
     */
    Long create(ShopCreateRequest request);

    /**
     * Read a shop by its identifier.
     */
    Optional<ShopDTO> read(Long id);

    /**
     * List all active shops with pagination.
     */
    Page<ShopDTO> readAll(Pageable pageable);

    /**
     * Update an existing shop's profile and address.
     */
    void update(Long id, ShopUpdateRequest request);

    /**
     * Soft-delete a shop by its identifier.
     */
    void delete(Long id);

}
