package com.sashia.ecommerce.media.internal;

import com.sashia.ecommerce.media.Media;
import com.sashia.ecommerce.media.MediaStatus;
import com.sashia.ecommerce.media.dto.MediaContent;
import com.sashia.ecommerce.media.dto.MediaResponse;
import com.sashia.ecommerce.media.dto.MediaUploadRequest;
import org.springframework.core.io.Resource;

import java.util.Map;

final class MediaMapper {

    private static final String FILES_PATH = "/media/files/";

    private MediaMapper() {
    }

    public static MediaResponse toDTO(Media media) {
        return new MediaResponse(
                media.getId(),
                FILES_PATH + media.getSlug(),
                media.getOriginalName(),
                media.getMimeType(),
                media.getExtension(),
                media.getSize(),
                metadataInt(media.getMetadata(), "width"),
                metadataInt(media.getMetadata(), "height"),
                media.getStatus(),
                media.getResourceType(),
                media.getResourceId(),
                media.getDisplayOrder(),
                media.getDescription(),
                media.getCreatedAt(),
                media.getUpdatedAt()
        );
    }

    public static Media toEntity(
            String slug,
            String storageKey,
            String originalName,
            long size,
            String checksum,
            String mimeType,
            String extension,
            MediaUploadRequest request,
            int displayOrder
    ) {
        Media media = new Media();
        media.setSlug(slug);
        media.setStorageKey(storageKey);
        media.setOriginalName(originalName);
        media.setChecksum(checksum);
        media.setSize(size);
        media.setMimeType(mimeType);
        media.setExtension(extension);
        media.setStatus(request.resourceType() == null ? MediaStatus.DRAFT : MediaStatus.SAVED);
        media.setResourceType(request.resourceType());
        media.setResourceId(request.resourceId());
        media.setDescription(request.description());
        media.setDisplayOrder(displayOrder);
        return media;
    }

    public static MediaContent toContent(Media media, Resource resource) {
        return new MediaContent(
                resource,
                media.getSlug(),
                media.getMimeType(),
                media.getSize(),
                media.getChecksum(),
                true
        );
    }

    private static Integer metadataInt(Map<String, Object> metadata, String key) {
        if (metadata == null)
            return null;
        return metadata.get(key) instanceof Number number ? number.intValue() : null;
    }

}
