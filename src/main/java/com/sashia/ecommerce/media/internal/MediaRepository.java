package com.sashia.ecommerce.media.internal;

import com.sashia.ecommerce.media.Media;
import com.sashia.ecommerce.media.MediaResourceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MediaRepository extends JpaRepository<Media, Long>, JpaSpecificationExecutor<Media> {

    Optional<Media> findBySlug(String slug);

    List<Media> findAllByResourceTypeAndResourceIdOrderByDisplayOrderAscIdAsc(MediaResourceType resourceType, Long resourceId);

    List<Media> findAllByResourceTypeAndResourceIdInOrderByDisplayOrderAscIdAsc(MediaResourceType resourceType, Collection<Long> resourceIds);

}
