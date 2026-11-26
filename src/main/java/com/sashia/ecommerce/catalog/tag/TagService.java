package com.sashia.ecommerce.catalog.tag;

import com.sashia.ecommerce.catalog.tag.dto.TagCreateRequest;
import com.sashia.ecommerce.catalog.tag.dto.TagResponse;
import com.sashia.ecommerce.catalog.tag.dto.TagSearchRequest;
import com.sashia.ecommerce.catalog.tag.dto.TagUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.Set;

/**
 * Application service for managing catalog tags.
 */
public interface TagService {

    /**
     * Create a new tag and return its generated identifier.
     */
    Long create(TagCreateRequest tag);

    /**
     * Read a tag by its identifier.
     */
    Optional<TagResponse> read(Long id);

    /**
     * Search tags with pagination.
     */
    Page<TagResponse> readAll(TagSearchRequest search, Pageable pageable);

    /**
     * Load all {@link Tag} entities for the given identifiers, failing if any are missing.
     */
    Set<Tag> findAllByIds(Set<Long> ids);

    /**
     * Update an existing tag.
     */
    void update(Long id, TagUpdateRequest tag);

    /**
     * Delete a tag by its identifier.
     */
    void delete(Long id);

}
