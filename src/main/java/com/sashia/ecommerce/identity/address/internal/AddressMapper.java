package com.sashia.ecommerce.identity.address.internal;

import com.sashia.ecommerce.identity.address.Address;
import com.sashia.ecommerce.identity.address.dto.AddressCreateRequest;
import com.sashia.ecommerce.identity.address.dto.AddressResponse;
import com.sashia.ecommerce.identity.address.dto.AddressUpdateRequest;
import com.sashia.ecommerce.identity.user.User;
import com.sashia.shared.exception.InvalidResourceException;

import java.util.Locale;

final class AddressMapper {

    private AddressMapper() {
    }

    static Address toEntity(AddressCreateRequest request, User user, Province province) {
        Address address = new Address();
        address.setUser(user);
        address.setProvince(province);
        address.setAddressType(parseAddressType(request.addressType()));
        address.setAddressLine(request.addressLine().trim());
        address.setPostalCode(request.postalCode());
        address.setLatitude(request.latitude());
        address.setLongitude(request.longitude());
        address.setDescription(request.description());
        return address;
    }

    static void update(Address address, AddressUpdateRequest request, Province province) {
        address.setProvince(province);
        address.setAddressType(parseAddressType(request.addressType()));
        address.setAddressLine(request.addressLine().trim());
        address.setPostalCode(request.postalCode());
        address.setLatitude(request.latitude());
        address.setLongitude(request.longitude());
        address.setDescription(request.description());
    }

    static AddressResponse toResponse(Address address) {
        return new AddressResponse(
                address.id(),
                address.addressType() != null ? address.addressType().name() : null,
                address.province() != null ? address.province().getId() : null,
                address.province() != null ? address.province().getName() : null,
                address.addressLine(),
                address.postalCode(),
                address.latitude(),
                address.longitude(),
                address.description(),
                address.createdAt(),
                address.updatedAt()
        );
    }

    private static AddressType parseAddressType(String raw) {
        try {
            return AddressType.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidResourceException("address.type.invalid");
        }
    }

}
