package com.sashia.ecommerce.media;

import com.sashia.ecommerce.media.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Application service for uploading, serving, associating, and deleting stored media assets.
 */
public interface MediaService {

    /**
     * Validate, store, and register one or more uploaded media files.
     */
    List<MediaResponse> upload(MediaUploadRequest request);

    /**
     * Upload media assets initially in draft state prior to resource association.
     */
    default List<MediaResponse> uploadDrafts(MediaUploadRequest request) {
        return upload(request);
    }

    /**
     * Search stored media records with pagination.
     */
    Page<MediaResponse> readAll(Pageable pageable, MediaSearchRequest search);

    /**
     * Read media metadata by identifier.
     */
    Optional<MediaResponse> read(Long id);

    /**
     * List all media assets attached to a given domain resource, ordered for display.
     */
    List<MediaResponse> readByResource(MediaResourceType resourceType, Long resourceId);

    /**
     * Batch-load media assets for multiple domain resources of the same type, grouped by resource identifier.
     */
    Map<Long, List<MediaResponse>> readByResourceIds(MediaResourceType resourceType, Collection<Long> resourceIds);

    /**
     * Load binary content and metadata for serving a media asset by its public slug.
     */
    MediaContent loadContent(String slug);

    /**
     * Update media metadata such as display order, alt/description, or attachment state.
     */
    void update(Long id, MediaUpdateRequest request);

    /**
     * Synchronize the ordered set of media identifiers attached to a given resource.
     */
    List<MediaResponse> sync(MediaResourceType resourceType, Long resourceId, List<Long> mediaIds);

    /**
     * Delete a single media asset by identifier.
     */
    void delete(Long id);

    /**
     * Delete all media assets linked to the specified domain resource.
     */
    void deleteByResource(MediaResourceType resourceType, Long resourceId);

}
