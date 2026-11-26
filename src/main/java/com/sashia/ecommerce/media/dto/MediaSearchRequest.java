package com.sashia.ecommerce.media.dto;

import com.sashia.ecommerce.media.MediaResourceType;
import com.sashia.ecommerce.media.MediaStatus;
import org.jspecify.annotations.Nullable;

public record MediaSearchRequest(
        @Nullable MediaStatus status,
        @Nullable MediaResourceType resourceType,
        @Nullable Long resourceId,
        @Nullable Long ownerId,
        @Nullable String mimeType,
        @Nullable String name
) {
}
