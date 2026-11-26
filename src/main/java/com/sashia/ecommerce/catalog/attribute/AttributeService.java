package com.sashia.ecommerce.catalog.attribute;

import com.sashia.ecommerce.catalog.attribute.dto.AttributeCreateRequest;
import com.sashia.ecommerce.catalog.attribute.dto.AttributeResponse;
import com.sashia.ecommerce.catalog.attribute.dto.AttributeSearchRequest;
import com.sashia.ecommerce.catalog.attribute.dto.AttributeUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for managing catalog item attributes and their allowed values.
 */
public interface AttributeService {

    /**
     * Create a new attribute with its initial values and return its identifier.
     */
    Long create(AttributeCreateRequest attribute);

    /**
     * Read an attribute with its values by identifier.
     */
    Optional<AttributeResponse> read(Long id);

    /**
     * Search attributes with pagination.
     */
    Page<AttributeResponse> readAll(Pageable pageable, AttributeSearchRequest search);

    /**
     * Update an existing attribute and its values.
     */
    void update(Long id, AttributeUpdateRequest attribute);

    /**
     * Delete an attribute by its identifier.
     */
    void delete(Long id);

}
