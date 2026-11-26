package com.sashia.ecommerce.identity.address.internal;

import com.sashia.ecommerce.identity.address.Address;
import com.sashia.ecommerce.identity.address.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;

    @Override
    public Optional<Address> findEntityById(Long id) {
        return addressRepository.findById(id);
    }

}
