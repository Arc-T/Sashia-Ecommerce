package com.sashia.ecommerce.shop.internal;

import com.sashia.ecommerce.shop.ShopService;
import com.sashia.ecommerce.shop.dto.ShopCreateRequest;
import com.sashia.ecommerce.shop.dto.ShopDTO;
import com.sashia.ecommerce.shop.dto.ShopUpdateRequest;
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
@RequestMapping(path = "/shops")
class ShopController {

    private final ShopService shopService;

    @GetMapping
    @PreAuthorize("hasAuthority('READ_ALL_SHOPS')")
    ResponseEntity<Page<ShopDTO>> readAll(Pageable pageable) {
        return ResponseEntity.ok(shopService.readAll(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_SHOP')")
    ResponseEntity<ShopDTO> read(@PathVariable Long id) {
        return ResponseEntity.of(shopService.read(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_SHOP')")
    ResponseEntity<Void> create(@RequestBody @Valid ShopCreateRequest request) {
        return ResponseEntity.created(URI.create("/shops/" + shopService.create(request))).build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_SHOP')")
    ResponseEntity<Void> update(@PathVariable Long id, @RequestBody @Valid ShopUpdateRequest request) {
        shopService.update(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_SHOP')")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        shopService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
