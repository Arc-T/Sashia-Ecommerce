package com.sashia.ecommerce.billing.invoice.internal;

import com.sashia.ecommerce.billing.invoice.Invoice;
import com.sashia.ecommerce.billing.invoice.InvoiceService;
import com.sashia.ecommerce.billing.invoice.dto.InvoiceResponse;
import com.sashia.ecommerce.ordering.order.Order;
import com.sashia.ecommerce.ordering.order.OrderService;
import com.sashia.ecommerce.ordering.order.dto.OrderStatusType;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.ResourceNotFoundException;
import com.sashia.shared.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class InvoiceServiceImpl implements InvoiceService {

    private final OrderService orderService;
    private final InvoiceRepository invoiceRepository;

    @Override
    @Transactional
    public InvoiceResponse issueForOrder(Long orderId) {
        Order order = orderService.findEntityById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("order.not.found"));
        requireOwnership(order);

        Optional<Invoice> existing = invoiceRepository.findByOrderIdWithFullDetails(orderId);
        if (existing.isPresent()) {
            return InvoiceMapper.toResponse(existing.get());
        }

        if (order.getStatus() == OrderStatusType.CANCELED || order.getStatus() == OrderStatusType.REJECTED) {
            throw new BusinessRuleException("order.status.transition.invalid");
        }

        String invoiceNumber = "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Invoice saved = invoiceRepository.save(InvoiceMapper.toEntity(order, invoiceNumber));
        return InvoiceMapper.toResponse(saved);
    }

    @Override
    public Optional<InvoiceResponse> read(Long id) {
        return invoiceRepository.findByIdWithFullDetails(id).map(invoice -> {
            requireOwnership(invoice.getOrder());
            return InvoiceMapper.toResponse(invoice);
        });
    }

    @Override
    public Optional<InvoiceResponse> readByOrder(Long orderId) {
        return invoiceRepository.findByOrderIdWithFullDetails(orderId).map(invoice -> {
            requireOwnership(invoice.getOrder());
            return InvoiceMapper.toResponse(invoice);
        });
    }

    /* ********************************** HELPERS ************************************* */

    private void requireOwnership(Order order) {
        if (SecurityUtils.hasAnyAuthority("READ_ALL_ORDERS", "READ_ALL_INVOICES", "ROLE_SUPER_ADMIN")) {
            return;
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (order == null || order.getUser() == null || !Objects.equals(order.getUser().getId(), currentUserId)) {
            throw new AccessDeniedException("authorization.invalid");
        }
    }

}
