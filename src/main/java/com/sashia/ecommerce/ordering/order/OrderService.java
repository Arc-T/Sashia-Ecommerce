package com.sashia.ecommerce.ordering.order;

import com.sashia.ecommerce.ordering.order.dto.CheckoutRequest;
import com.sashia.ecommerce.ordering.order.dto.OrderDTO;
import com.sashia.ecommerce.ordering.order.dto.OrderSearchDTO;
import com.sashia.ecommerce.ordering.order.dto.OrderStatusType;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for order checkout, lookup, and lifecycle transitions.
 */
public interface OrderService {

    /**
     * Place a new order from the checkout request, apply promotions, and reserve stock.
     */
    Long create(CheckoutRequest request);

    /**
     * Read an order summary by its identifier, enforcing ownership for non-admin callers.
     */
    Optional<OrderDTO> read(Long id);

    /**
     * Load the managed {@link Order} entity with its user and order details for cross-module orchestration.
     */
    Optional<Order> findEntityById(Long id);

    /**
     * Search all orders with pagination (admin/staff view).
     */
    Page<OrderDTO> readAll(Pageable pageable, OrderSearchDTO search);

    /**
     * Search orders belonging to the currently authenticated user.
     */
    Page<OrderDTO> readAllMine(Pageable pageable, OrderSearchDTO search);

    /**
     * Update mutable order details and optionally trigger a status transition.
     */
    void update(Long id, OrderDTO order);

    /**
     * Cancel an existing order on behalf of its owner or an administrator and restore reserved stock.
     */
    void cancel(Long id, @Nullable String reason);

    /**
     * Move an order to a new status, append an {@code OrderTransaction} audit row,
     * and restore reserved stock when transitioning into a canceled or rejected state.
     *
     * @param orderId     target order
     * @param newStatus   status to apply
     * @param description human-readable reason (stored on the transaction)
     */
    void transitionStatus(Long orderId, OrderStatusType newStatus, String description);

}
