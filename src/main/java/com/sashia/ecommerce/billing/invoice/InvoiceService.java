package com.sashia.ecommerce.billing.invoice;

import com.sashia.ecommerce.billing.invoice.dto.InvoiceResponse;

import java.util.Optional;

/**
 * Application service for issuing and reading order invoice snapshots.
 */
public interface InvoiceService {

    /**
     * Issue (or return existing) invoice snapshot for the specified order, enforcing ownership.
     */
    InvoiceResponse issueForOrder(Long orderId);

    /**
     * Read an invoice by its identifier, enforcing ownership for non-admin callers.
     */
    Optional<InvoiceResponse> read(Long id);

    /**
     * Read the invoice associated with an order identifier, enforcing ownership for non-admin callers.
     */
    Optional<InvoiceResponse> readByOrder(Long orderId);

}
