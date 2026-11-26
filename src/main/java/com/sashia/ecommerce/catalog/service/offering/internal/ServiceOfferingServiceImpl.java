package com.sashia.ecommerce.catalog.service.offering.internal;

import com.sashia.ecommerce.catalog.category.Category;
import com.sashia.ecommerce.catalog.category.CategoryRepository;
import com.sashia.ecommerce.catalog.item.internal.ServiceOfferingSearchRequest;
import com.sashia.ecommerce.catalog.service.offering.ServiceOffering;
import com.sashia.ecommerce.catalog.service.offering.ServiceOfferingRepository;
import com.sashia.ecommerce.catalog.service.offering.ServiceOfferingService;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceOfferingCreateRequest;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceOfferingResponse;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceUpdateDTO;
import com.sashia.shared.exception.InvalidResourceException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ServiceOfferingServiceImpl implements ServiceOfferingService {

    private final CategoryRepository categoryRepository;
    private final ServiceOfferingRepository serviceOfferingRepository;

    @Override
    @Transactional
    public Long create(ServiceOfferingCreateRequest service) {
        Category category = findServiceGroup(service.serviceGroupId());
        ServiceOffering entity = ServiceOfferingMapper.toEntity(service, category);
        return serviceOfferingRepository.save(entity).getId();
    }

    @Override
    public Optional<ServiceOfferingResponse> read(Long id) {
        return serviceOfferingRepository.findByIdWithDetails(id)
                .map(ServiceOfferingMapper::toResponse);
    }

    @Override
    public Page<ServiceOfferingResponse> readAll(Pageable pageable, ServiceOfferingSearchRequest search) {
        return serviceOfferingRepository.findAll(ServiceOfferingSpecification.bySearch(search), pageable)
                .map(ServiceOfferingMapper::toResponse);
    }

    @Override
    @Transactional
    public void update(Long id, ServiceUpdateDTO service) {
        ServiceOffering existing = serviceOfferingRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new InvalidResourceException("service.not.found"));
        Category category = findServiceGroup(service.serviceGroupId());
        ServiceOfferingMapper.update(existing, service, category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ServiceOffering existing = serviceOfferingRepository.findById(id)
                .orElseThrow(() -> new InvalidResourceException("service.not.found"));
        serviceOfferingRepository.delete(existing);
    }

    private Category findServiceGroup(Long serviceGroupId) {
        return categoryRepository.findById(serviceGroupId)
                .orElseThrow(() -> new InvalidResourceException("service.serviceGroup.invalid"));
    }

}
