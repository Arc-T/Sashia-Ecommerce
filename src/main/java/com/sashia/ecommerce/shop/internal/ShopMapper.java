package com.sashia.ecommerce.shop.internal;

import com.sashia.ecommerce.identity.address.Address;
import com.sashia.ecommerce.shop.dto.ShopCreateRequest;
import com.sashia.ecommerce.shop.dto.ShopDTO;
import com.sashia.ecommerce.shop.dto.ShopStatus;
import com.sashia.ecommerce.shop.dto.ShopUpdateRequest;

final class ShopMapper {

    private ShopMapper() {
    }

    static Shop toEntity(ShopCreateRequest request, Address address) {
        Shop shop = new Shop();
        shop.setName(request.name());
        shop.setPhone(request.phone());
        shop.setAddress(address);
        shop.setStatus(request.status() != null ? request.status() : ShopStatus.PENDING);
        shop.setDescription(request.description());
        return shop;
    }

    static void update(Shop shop, ShopUpdateRequest request, Address address) {
        shop.setName(request.name());
        shop.setPhone(request.phone());
        shop.setAddress(address);
        if (request.status() != null) {
            shop.setStatus(request.status());
        }
        shop.setDescription(request.description());
    }

    static ShopDTO toDTO(Shop shop) {
        return new ShopDTO(
                shop.getId(),
                shop.getName(),
                shop.getPhone(),
                shop.getStatus(),
                shop.getDescription(),
                shop.getCreatedAt(),
                shop.getUpdatedAt(),
                shop.getDeletedAt()
        );
    }

}
