package com.sashia.ecommerce.billing.invoice.internal;

import com.sashia.ecommerce.billing.invoice.InvoiceService;
import com.sashia.ecommerce.billing.invoice.dto.InvoiceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/invoices")
class InvoiceController {

    private final InvoiceService invoiceService;

    @PostMapping("/orders/{orderId}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<InvoiceResponse> issueForOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(invoiceService.issueForOrder(orderId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<InvoiceResponse> read(@PathVariable Long id) {
        return ResponseEntity.of(invoiceService.read(id));
    }

    @GetMapping("/orders/{orderId}")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<InvoiceResponse> readByOrder(@PathVariable Long orderId) {
        return ResponseEntity.of(invoiceService.readByOrder(orderId));
    }

}
