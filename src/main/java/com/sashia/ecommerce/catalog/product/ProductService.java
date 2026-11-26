package com.sashia.ecommerce.catalog.product;

import com.sashia.ecommerce.catalog.item.dto.ItemSummaryResponse;
import com.sashia.ecommerce.catalog.item.internal.ProductSearchRequest;
import com.sashia.ecommerce.catalog.product.dto.ProductCreateRequest;
import com.sashia.ecommerce.catalog.product.dto.ProductResponse;
import com.sashia.ecommerce.catalog.product.dto.ProductUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for managing products, variants, promotions, and product media.
 */
public interface ProductService {

    /**
     * Create a new product with variants and sync attached media.
     */
    Long create(ProductCreateRequest request);

    /**
     * Read full product details with active promotions and attached media.
     */
    Optional<ProductResponse> read(Long id);

    /**
     * Search products with pagination and compute promotional pricing summaries.
     */
    Page<ItemSummaryResponse> readAll(Pageable pageable, ProductSearchRequest search);

    /**
     * Update an existing product, its variants, tags, and attached media.
     */
    void update(Long id, ProductUpdateRequest request);

    /**
     * Soft-delete a product item and remove associated media references.
     */
    void delete(Long id);

}
