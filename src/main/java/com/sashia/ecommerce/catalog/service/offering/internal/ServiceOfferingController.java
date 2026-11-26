package com.sashia.ecommerce.catalog.service.offering.internal;

import com.sashia.ecommerce.catalog.item.internal.ServiceOfferingSearchRequest;
import com.sashia.ecommerce.catalog.service.offering.ServiceOfferingService;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceOfferingCreateRequest;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceOfferingResponse;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceUpdateDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/service-offerings")
class ServiceOfferingController {

    private final ServiceOfferingService serviceOfferingService;

    @GetMapping
    @PreAuthorize("hasAuthority('READ_ALL_SERVICES')")
    ResponseEntity<Page<ServiceOfferingResponse>> readAll(Pageable pageable, ServiceOfferingSearchRequest search) {
        return ResponseEntity.ok(serviceOfferingService.readAll(pageable, search));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_SERVICE')")
    ResponseEntity<ServiceOfferingResponse> read(@PathVariable Long id) {
        return ResponseEntity.of(serviceOfferingService.read(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_SERVICE')")
    ResponseEntity<Void> create(@RequestBody @Valid ServiceOfferingCreateRequest service) {
        return ResponseEntity.created(URI.create("/service-offerings/" + serviceOfferingService.create(service)))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_SERVICE')")
    ResponseEntity<Void> update(@PathVariable Long id, @RequestBody @Valid ServiceUpdateDTO service) {
        serviceOfferingService.update(id, service);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_SERVICE')")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        serviceOfferingService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
