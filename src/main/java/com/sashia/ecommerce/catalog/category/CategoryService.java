package com.sashia.ecommerce.catalog.category;

import com.sashia.ecommerce.catalog.category.dto.CategoryCreateRequest;
import com.sashia.ecommerce.catalog.category.dto.CategoryResponse;
import com.sashia.ecommerce.catalog.category.dto.CategorySearchRequest;
import com.sashia.ecommerce.catalog.category.dto.CategoryUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for managing catalog categories.
 */
public interface CategoryService {

    /**
     * Create a new category and return its generated identifier.
     */
    Long create(CategoryCreateRequest category);

    /**
     * Read a category by its identifier.
     */
    Optional<CategoryResponse> read(Long id);

    /**
     * Search categories with pagination.
     */
    Page<CategoryResponse> readAll(Pageable pageable, CategorySearchRequest search);

    /**
     * Update an existing category.
     */
    void update(Long id, CategoryUpdateRequest category);

    /**
     * Delete a category by its identifier when it has no assigned items.
     */
    void delete(Long id);

}
