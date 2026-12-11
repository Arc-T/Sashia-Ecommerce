package com.sashia.ecommerce.storefront.internal;

import com.sashia.ecommerce.storefront.StorefrontService;
import com.sashia.ecommerce.storefront.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/storefront")
class StorefrontController {

    private final StorefrontService storefrontService;

    @GetMapping("/products")
    @PreAuthorize("permitAll()")
    ResponseEntity<Page<StorefrontProductSummaryResponse>> readProducts(
            Pageable pageable,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId
    ) {
        return ResponseEntity.ok(storefrontService.readProducts(pageable, name, categoryId));
    }

    @GetMapping("/products/{id}")
    @PreAuthorize("permitAll()")
    ResponseEntity<StorefrontProductDetailResponse> readProduct(@PathVariable Long id) {
        return ResponseEntity.of(storefrontService.readProduct(id));
    }

    @GetMapping("/categories")
    @PreAuthorize("permitAll()")
    ResponseEntity<List<StorefrontCategoryResponse>> readCategories() {
        return ResponseEntity.ok(storefrontService.readCategories());
    }

    @GetMapping("/filters")
    @PreAuthorize("permitAll()")
    ResponseEntity<StorefrontFiltersResponse> readFilters(@RequestParam(required = false) Long categoryId) {
        return ResponseEntity.ok(storefrontService.readFilters(categoryId));
    }

    @GetMapping("/delivery-methods")
    @PreAuthorize("permitAll()")
    ResponseEntity<List<StorefrontDeliveryMethodResponse>> readDeliveryMethods() {
        return ResponseEntity.ok(storefrontService.readDeliveryMethods());
    }

}
