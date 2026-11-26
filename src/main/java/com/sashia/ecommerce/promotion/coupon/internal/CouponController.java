package com.sashia.ecommerce.promotion.coupon.internal;

import com.sashia.ecommerce.promotion.coupon.CouponService;
import com.sashia.ecommerce.promotion.coupon.dto.*;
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
@RequestMapping(path = "/coupons")
class CouponController {

    private final CouponService couponService;

    @GetMapping
    @PreAuthorize("hasAuthority('READ_ALL_COUPONS') or hasAuthority('READ_ALL_DISCOUNTS')")
    ResponseEntity<Page<CouponResponse>> readAll(CouponSearchRequest search, Pageable pageable) {
        return ResponseEntity.ok(couponService.readAll(search, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_COUPON') or hasAuthority('READ_DISCOUNT')")
    ResponseEntity<CouponResponse> read(@PathVariable Long id) {
        return ResponseEntity.of(couponService.read(id));
    }

    @GetMapping("/validate/{code}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<CouponValidateResponse> validate(@PathVariable String code) {
        return ResponseEntity.ok(couponService.validate(code));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_COUPON') or hasAuthority('CREATE_DISCOUNT')")
    ResponseEntity<Void> create(@RequestBody @Valid CouponCreateRequest request) {
        Long id = couponService.create(request);
        return ResponseEntity.created(URI.create("/coupons/" + id)).build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_COUPON') or hasAuthority('UPDATE_DISCOUNT')")
    ResponseEntity<Void> update(@PathVariable Long id, @RequestBody @Valid CouponUpdateRequest request) {
        couponService.update(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_COUPON') or hasAuthority('DELETE_DISCOUNT')")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        couponService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
