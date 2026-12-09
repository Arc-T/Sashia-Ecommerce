package com.sashia.ecommerce.identity.address.internal;

import com.sashia.ecommerce.identity.address.Address;
import com.sashia.ecommerce.identity.address.AddressService;
import com.sashia.ecommerce.identity.address.dto.AddressCreateRequest;
import com.sashia.ecommerce.identity.address.dto.AddressResponse;
import com.sashia.ecommerce.identity.address.dto.AddressUpdateRequest;
import com.sashia.ecommerce.identity.user.User;
import com.sashia.ecommerce.identity.user.UserService;
import com.sashia.shared.exception.ResourceNotFoundException;
import com.sashia.shared.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class AddressServiceImpl implements AddressService {

    private final UserService userService;
    private final AddressRepository addressRepository;
    private final ProvinceRepository provinceRepository;

    @Override
    @Transactional
    public Long create(AddressCreateRequest request) {
        User user = userService.getReference(SecurityUtils.getCurrentUserId());
        Province province = provinceRepository.findById(request.provinceId())
                .orElseThrow(() -> new ResourceNotFoundException("address.province.not.found"));
        Address address = AddressMapper.toEntity(request, user, province);
        return addressRepository.save(address).id();
    }

    @Override
    public Optional<AddressResponse> read(Long id) {
        return addressRepository.findByIdWithDetails(id).map(address -> {
            requireOwnership(address);
            return AddressMapper.toResponse(address);
        });
    }

    @Override
    public List<AddressResponse> readAllMine() {
        return addressRepository.findAllByUserIdWithProvince(SecurityUtils.getCurrentUserId()).stream()
                .map(AddressMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void update(Long id, AddressUpdateRequest request) {
        Address address = addressRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("address.not.found"));
        requireOwnership(address);

        Province province = provinceRepository.findById(request.provinceId())
                .orElseThrow(() -> new ResourceNotFoundException("address.province.not.found"));
        AddressMapper.update(address, request, province);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Address address = addressRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("address.not.found"));
        requireOwnership(address);
        addressRepository.delete(address);
    }

    @Override
    public Optional<Address> findEntityById(Long id) {
        return addressRepository.findById(id);
    }

    /* ********************************** HELPERS ************************************* */

    private void requireOwnership(Address address) {
        if (SecurityUtils.hasAuthority("ROLE_SUPER_ADMIN")) {
            return;
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (address.user() == null || !Objects.equals(address.user().getId(), currentUserId)) {
            throw new AccessDeniedException("authorization.invalid");
        }
    }

}
