package com.sashia.ecommerce.identity.address;

import java.util.Optional;

/**
 * Application service for cross-module address entity lookups.
 */
public interface AddressService {

    /**
     * Load the managed {@link Address} entity by its identifier.
     */
    Optional<Address> findEntityById(Long id);

}
