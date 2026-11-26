package com.sashia.ecommerce.ordering.delivery;

import com.sashia.ecommerce.ordering.delivery.internal.DeliveryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for querying available delivery options with promotional pricing applied.
 */
public interface DeliveryService {

    /**
     * Read a delivery option summary by identifier.
     */
    Optional<DeliveryDTO> read(Long id);

    /**
     * List all delivery options with pagination and evaluate applicable delivery promotions.
     */
    Page<DeliveryDTO> readAll(Pageable pageable);

}
