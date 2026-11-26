package com.sashia.ecommerce.ordering.order.internal;

import com.sashia.ecommerce.ordering.order.OrderService;
import com.sashia.ecommerce.ordering.order.dto.CheckoutRequest;
import com.sashia.ecommerce.ordering.order.dto.OrderDTO;
import com.sashia.ecommerce.ordering.order.dto.OrderSearchDTO;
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
@RequestMapping(path = "/orders")
class OrderController {

    private final OrderService orderService;

    @GetMapping
    @PreAuthorize("hasAuthority('READ_ALL_ORDERS')")
    ResponseEntity<Page<OrderDTO>> readAll(Pageable pageable, OrderSearchDTO search) {
        return ResponseEntity.ok(orderService.readAll(pageable, search));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('READ_MY_ORDERS')")
    ResponseEntity<Page<OrderDTO>> readAllMine(Pageable pageable, OrderSearchDTO search) {
        return ResponseEntity.ok(orderService.readAllMine(pageable, search));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_ORDER') or hasAuthority('READ_ALL_ORDERS')")
    ResponseEntity<OrderDTO> read(@PathVariable Long id) {
        return ResponseEntity.of(orderService.read(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_ORDER')")
    ResponseEntity<Void> create(@RequestBody @Valid CheckoutRequest request) {
        return ResponseEntity.created(URI.create("/orders/" + orderService.create(request))).build();
    }

}
