package com.sashia.ecommerce.identity.address;

import com.sashia.ecommerce.identity.address.dto.AddressCreateRequest;
import com.sashia.ecommerce.identity.address.dto.AddressResponse;
import com.sashia.ecommerce.identity.address.dto.AddressUpdateRequest;

import java.util.List;
import java.util.Optional;

/**
 * Application service for managing customer delivery addresses and cross-module address lookups.
 */
public interface AddressService {

    /**
     * Create a new address owned by the currently authenticated user and return its identifier.
     */
    Long create(AddressCreateRequest request);

    /**
     * Read an address by identifier, enforcing ownership for non-admin callers.
     */
    Optional<AddressResponse> read(Long id);

    /**
     * List all active addresses belonging to the currently authenticated user.
     */
    List<AddressResponse> readAllMine();

    /**
     * Update an existing address, enforcing ownership for non-admin callers.
     */
    void update(Long id, AddressUpdateRequest request);

    /**
     * Soft-delete an address, enforcing ownership for non-admin callers.
     */
    void delete(Long id);

    /**
     * Load the managed {@link Address} entity by its identifier.
     */
    Optional<Address> findEntityById(Long id);

}
