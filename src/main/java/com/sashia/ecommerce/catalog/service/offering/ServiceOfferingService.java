package com.sashia.ecommerce.catalog.service.offering;

import com.sashia.ecommerce.catalog.item.internal.ServiceOfferingSearchRequest;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceOfferingCreateRequest;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceOfferingResponse;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for catalog service offerings.
 */
public interface ServiceOfferingService {

    /**
     * Create a new service offering and return its generated identifier.
     */
    Long create(ServiceOfferingCreateRequest service);

    /**
     * Read a service offering with its details by identifier.
     */
    Optional<ServiceOfferingResponse> read(Long id);

    /**
     * Search service offerings with pagination.
     */
    Page<ServiceOfferingResponse> readAll(Pageable pageable, ServiceOfferingSearchRequest filter);

    /**
     * Update an existing service offering.
     */
    void update(Long id, ServiceUpdateDTO service);

    /**
     * Delete a service offering by identifier.
     */
    void delete(Long id);

}
