package com.sashia.ecommerce.catalog.item;

import com.sashia.ecommerce.catalog.item.dto.ItemSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for querying catalog items.
 */
public interface ItemService {

    /**
     * Read a paginated list of catalog items.
     */
    Page<ItemSummaryResponse> readAll(Pageable pageable);

    /**
     * Read a single catalog item summary by its identifier.
     */
    Optional<ItemSummaryResponse> read(Long id);

}
