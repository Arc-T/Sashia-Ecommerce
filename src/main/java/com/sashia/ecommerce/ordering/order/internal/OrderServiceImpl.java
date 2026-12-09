package com.sashia.ecommerce.ordering.order.internal;

import com.sashia.ecommerce.catalog.item.ItemVariantResponse;
import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.catalog.item.variant.ItemVariantRepository;
import com.sashia.ecommerce.identity.user.User;
import com.sashia.ecommerce.identity.user.UserService;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryOption;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryOptionRepository;
import com.sashia.ecommerce.ordering.order.Order;
import com.sashia.ecommerce.ordering.order.OrderDetails;
import com.sashia.ecommerce.ordering.order.OrderRepository;
import com.sashia.ecommerce.ordering.order.OrderService;
import com.sashia.ecommerce.ordering.order.dto.CheckoutRequest;
import com.sashia.ecommerce.ordering.order.dto.OrderDTO;
import com.sashia.ecommerce.ordering.order.dto.OrderSearchDTO;
import com.sashia.ecommerce.ordering.order.dto.OrderStatusType;
import com.sashia.ecommerce.ordering.order.status.OrderStatus;
import com.sashia.ecommerce.ordering.order.status.OrderStatusRepository;
import com.sashia.ecommerce.ordering.order.transaction.OrderTransaction;
import com.sashia.ecommerce.ordering.order.transaction.OrderTransactionRepository;
import com.sashia.ecommerce.pricing.PricingService;
import com.sashia.ecommerce.pricing.dto.OrderPricingResult;
import com.sashia.ecommerce.pricing.dto.PricingLineRequest;
import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.coupon.Coupon;
import com.sashia.ecommerce.promotion.coupon.CouponService;
import com.sashia.ecommerce.promotion.engine.PromotionEngine;
import com.sashia.ecommerce.promotion.engine.dto.AppliedPromotion;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.ResourceNotFoundException;
import com.sashia.shared.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final UserService userService;
    private final CouponService couponService;
    private final PricingService pricingService;
    private final OrderRepository orderRepository;
    private final PromotionEngine promotionEngine;
    private final OrderStatusRepository orderStatusRepository;
    private final ItemVariantRepository itemVariantRepository;
    private final DeliveryOptionRepository deliveryOptionRepository;
    private final OrderTransactionRepository orderTransactionRepository;

    @Override
    @Transactional
    public Long create(CheckoutRequest request) {
        DeliveryOption deliveryOption = deliveryOptionRepository.findById(request.delivery().deliveryOptionId())
                .orElseThrow(() -> new ResourceNotFoundException("item.delivery.not.found"));

        List<ItemVariant> itemVariants = resolveItemVariants(request);
        pricingService.resolveConsistentCurrency(itemVariants, deliveryOption);

        User user = userService.getReference(SecurityUtils.getCurrentUserId());

        Coupon coupon = null;
        if (StringUtils.hasText(request.coupon())) {
            coupon = couponService.resolveUsableCoupon(request.coupon());
            couponService.consumeUsage(coupon.getId(), SecurityUtils.getCurrentUserId());
        }

        String paymentMethodName = request.paymentMethod() != null ? request.paymentMethod().name() : null;
        String channel = StringUtils.hasText(request.channel()) ? request.channel() : "WEB";
        promotionEngine.apply(new CartPromotionRequest(coupon, deliveryOption, itemVariants, paymentMethodName, channel));

        List<PricingLineRequest> itemLines = itemVariants.stream()
                .map(variant -> PricingLineRequest.from(variant, variant.calculateTotalDiscountAmount()))
                .toList();
        PricingLineRequest deliveryLine = PricingLineRequest.from(
                deliveryOption,
                deliveryOption.calculateTotalDiscountAmount()
        );
        OrderPricingResult pricingResult = pricingService.calculateOrder(itemLines, deliveryLine, BigDecimal.ZERO);

        Order order = OrderMapper.toEntity(
                request,
                user,
                deliveryOption,
                itemVariants,
                pricingResult,
                generateOrderNumber()
        );

        Set<Promotion> orderPromotions = new LinkedHashSet<>();
        if (coupon != null && coupon.getPromotion() != null) {
            orderPromotions.add(coupon.getPromotion());
        }
        if (deliveryOption.getAppliedPromotions() != null) {
            for (AppliedPromotion ap : deliveryOption.getAppliedPromotions()) {
                orderPromotions.add(ap.promotion());
            }
        }
        order.setPromotions(orderPromotions);

        orderRepository.save(order);
        recordStatusTransition(order, OrderStatusType.PENDING, "Order created at checkout");
        reserveStock(itemVariants);

        return order.getId();
    }

    @Override
    public Optional<OrderDTO> read(Long id) {
        return orderRepository.findByIdWithDetails(id).map(order -> {
            requireOrderAccess(order, "READ_ALL_ORDERS");
            return OrderMapper.toDTO(order);
        });
    }

    @Override
    public Optional<Order> findEntityById(Long id) {
        return orderRepository.findByIdWithDetails(id);
    }

    @Override
    public Page<OrderDTO> readAll(Pageable pageable, OrderSearchDTO search) {
        return orderRepository.findAll(OrderSpecification.bySearch(null, search), pageable)
                .map(OrderMapper::toDTO);
    }

    @Override
    public Page<OrderDTO> readAllMine(Pageable pageable, OrderSearchDTO search) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return orderRepository.findAll(OrderSpecification.bySearch(currentUserId, search), pageable)
                .map(OrderMapper::toDTO);
    }

    @Override
    @Transactional
    public void update(Long id, OrderDTO request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("order.not.found"));

        if (request.description() != null) {
            order.setDescription(request.description());
        }
        if (request.status() != null && request.status() != order.getStatus()) {
            transitionStatus(id, request.status(), request.description());
        }
    }

    @Override
    @Transactional
    public void cancel(Long id, @Nullable String reason) {
        Order order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("order.not.found"));
        requireOrderAccess(order, "UPDATE_ORDER");
        String note = StringUtils.hasText(reason) ? reason : "Order canceled";
        transitionStatus(id, OrderStatusType.CANCELED, note);
    }

    @Override
    @Transactional
    public void transitionStatus(Long orderId, OrderStatusType newStatus, String description) {
        Order order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("order.not.found"));

        OrderStatusType current = order.getStatus();
        if (current == newStatus) {
            return;
        }

        if (current == null || !current.canTransitionTo(newStatus)) {
            throw new BusinessRuleException("order.status.transition.invalid");
        }

        order.setStatus(newStatus);
        orderRepository.save(order);
        recordStatusTransition(order, newStatus, description);

        if ((newStatus == OrderStatusType.CANCELED || newStatus == OrderStatusType.REJECTED)
                && holdsStock(current)) {
            releaseStock(order.getOrderDetails());
        }
    }

    /* ********************************* RESOLUTION *********************************** */

    private List<ItemVariant> resolveItemVariants(CheckoutRequest request) {
        List<ItemVariant> itemVariants = new ArrayList<>(request.items().size());

        for (var cartItem : request.items()) {
            ItemVariantResponse cartItemVariant = cartItem.itemVariants().getFirst();

            ItemVariant itemVariant = itemVariantRepository
                    .findByIdAndItemIdForUpdate(cartItemVariant.id(), cartItem.id())
                    .orElseThrow(() -> new ResourceNotFoundException("item.not.found"));

            if (itemVariant.getStock() < cartItemVariant.quantity()) {
                throw new BusinessRuleException("checkout.item.stock.exceed");
            }

            itemVariant.setQuantity(cartItemVariant.quantity());
            itemVariants.add(itemVariant);
        }

        return itemVariants;
    }

    /* *********************************** STATUS ************************************* */

    private void recordStatusTransition(Order order, OrderStatusType type, String description) {
        OrderStatus status = orderStatusRepository.findByType(type)
                .orElseThrow(() -> new IllegalStateException("Missing OrderStatus row for type: " + type));

        OrderTransaction transaction = new OrderTransaction();
        transaction.setOrder(order);
        transaction.setOrderStatus(status);
        transaction.setDescription(description);

        orderTransactionRepository.save(transaction);
    }

    /* ************************** PERSISTENCE SIDE-EFFECTS ************************** */

    private void requireOrderAccess(Order order, String overrideAuthority) {
        if (SecurityUtils.hasAnyAuthority(overrideAuthority, "ROLE_SUPER_ADMIN")) {
            return;
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (order.getUser() == null || !Objects.equals(order.getUser().getId(), currentUserId)) {
            throw new AccessDeniedException("authorization.invalid");
        }
    }

    private static boolean holdsStock(OrderStatusType status) {
        return status == OrderStatusType.PENDING
                || status == OrderStatusType.PAID
                || status == OrderStatusType.APPROVED
                || status == OrderStatusType.PROCESSING;
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void reserveStock(List<ItemVariant> itemVariants) {
        for (ItemVariant itemVariant : itemVariants) {
            itemVariant.setStock(itemVariant.getStock() - itemVariant.getQuantity());
        }
        itemVariantRepository.saveAll(itemVariants);
    }

    private void releaseStock(Set<OrderDetails> details) {
        if (details == null || details.isEmpty()) {
            return;
        }
        List<ItemVariant> variants = new ArrayList<>(details.size());
        for (OrderDetails detail : details) {
            if (detail.getItemVariant() != null && detail.getQuantity() != null && detail.getQuantity() > 0) {
                ItemVariant variant = detail.getItemVariant();
                variant.setStock(variant.getStock() + detail.getQuantity());
                variants.add(variant);
            }
        }
        if (!variants.isEmpty()) {
            itemVariantRepository.saveAll(variants);
        }
    }

}
