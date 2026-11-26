package com.sashia.ecommerce.promotion.internal;

import com.sashia.ecommerce.promotion.PromotionService;
import com.sashia.ecommerce.promotion.dto.PromotionCreateRequest;
import com.sashia.ecommerce.promotion.dto.PromotionResponse;
import com.sashia.ecommerce.promotion.dto.PromotionSearchRequest;
import com.sashia.ecommerce.promotion.dto.PromotionUpdateRequest;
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
@RequestMapping(path = "/promotions")
class PromotionController {

    private final PromotionService promotionService;

    @GetMapping
    @PreAuthorize("hasAuthority('READ_ALL_PROMOTIONS') or hasAuthority('READ_ALL_DISCOUNTS')")
    ResponseEntity<Page<PromotionResponse>> readAll(PromotionSearchRequest search, Pageable pageable) {
        return ResponseEntity.ok(promotionService.readAll(search, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_PROMOTION') or hasAuthority('READ_DISCOUNT')")
    ResponseEntity<PromotionResponse> read(@PathVariable Long id) {
        return ResponseEntity.of(promotionService.read(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_PROMOTION') or hasAuthority('CREATE_DISCOUNT')")
    ResponseEntity<Void> create(@RequestBody @Valid PromotionCreateRequest request) {
        Long id = promotionService.create(request);
        return ResponseEntity.created(URI.create("/promotions/" + id)).build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_PROMOTION') or hasAuthority('UPDATE_DISCOUNT')")
    ResponseEntity<Void> update(@PathVariable Long id, @RequestBody @Valid PromotionUpdateRequest request) {
        promotionService.update(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_PROMOTION') or hasAuthority('DELETE_DISCOUNT')")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        promotionService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
