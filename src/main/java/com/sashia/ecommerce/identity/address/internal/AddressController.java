package com.sashia.ecommerce.identity.address.internal;

import com.sashia.ecommerce.identity.address.AddressService;
import com.sashia.ecommerce.identity.address.dto.AddressCreateRequest;
import com.sashia.ecommerce.identity.address.dto.AddressResponse;
import com.sashia.ecommerce.identity.address.dto.AddressUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/addresses")
class AddressController {

    private final AddressService addressService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<List<AddressResponse>> readAllMine() {
        return ResponseEntity.ok(addressService.readAllMine());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<AddressResponse> read(@PathVariable Long id) {
        return ResponseEntity.of(addressService.read(id));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<Void> create(@RequestBody @Valid AddressCreateRequest request) {
        return ResponseEntity.created(URI.create("/addresses/" + addressService.create(request))).build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<Void> update(@PathVariable Long id, @RequestBody @Valid AddressUpdateRequest request) {
        addressService.update(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        addressService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
