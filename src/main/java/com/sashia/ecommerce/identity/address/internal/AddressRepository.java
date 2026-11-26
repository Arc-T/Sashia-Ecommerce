package com.sashia.ecommerce.identity.address.internal;

import com.sashia.ecommerce.identity.address.Address;
import org.springframework.data.jpa.repository.JpaRepository;

interface AddressRepository extends JpaRepository<Address, Long> {
}
