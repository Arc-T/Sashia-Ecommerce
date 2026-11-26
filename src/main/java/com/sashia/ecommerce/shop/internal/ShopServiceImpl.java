package com.sashia.ecommerce.shop.internal;

import com.sashia.ecommerce.identity.address.Address;
import com.sashia.ecommerce.identity.address.AddressService;
import com.sashia.ecommerce.shop.ShopService;
import com.sashia.ecommerce.shop.dto.ShopCreateRequest;
import com.sashia.ecommerce.shop.dto.ShopDTO;
import com.sashia.ecommerce.shop.dto.ShopUpdateRequest;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ShopServiceImpl implements ShopService {

    private final AddressService addressService;
    private final ShopRepository shopRepository;

    @Override
    @Transactional
    public Long create(ShopCreateRequest request) {
        Address address = addressService.findEntityById(request.addressId())
                .orElseThrow(() -> new ResourceNotFoundException("resource.not.found"));
        Shop shop = ShopMapper.toEntity(request, address);
        return shopRepository.save(shop).getId();
    }

    @Override
    public Optional<ShopDTO> read(Long id) {
        return shopRepository.findById(id).map(ShopMapper::toDTO);
    }

    @Override
    public Page<ShopDTO> readAll(Pageable pageable) {
        return shopRepository.findAll(pageable).map(ShopMapper::toDTO);
    }

    @Override
    @Transactional
    public void update(Long id, ShopUpdateRequest request) {
        Shop shop = shopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("shop.not.found"));
        Address address = addressService.findEntityById(request.addressId())
                .orElseThrow(() -> new ResourceNotFoundException("resource.not.found"));
        ShopMapper.update(shop, request, address);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Shop shop = shopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("shop.not.found"));
        shopRepository.delete(shop);
    }

}
