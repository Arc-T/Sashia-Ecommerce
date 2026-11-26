package com.sashia.ecommerce.ordering.order.internal;

import com.sashia.ecommerce.catalog.item.dto.ItemType;
import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.identity.user.User;
import com.sashia.ecommerce.ordering.delivery.DeliveryDetails;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryOption;
import com.sashia.ecommerce.ordering.order.Order;
import com.sashia.ecommerce.ordering.order.OrderChargeType;
import com.sashia.ecommerce.ordering.order.OrderDetails;
import com.sashia.ecommerce.ordering.order.PricingDetails;
import com.sashia.ecommerce.ordering.order.dto.CheckoutRequest;
import com.sashia.ecommerce.ordering.order.dto.OrderDTO;
import com.sashia.ecommerce.ordering.order.dto.OrderStatusType;
import com.sashia.ecommerce.pricing.dto.LinePricingResult;
import com.sashia.ecommerce.pricing.dto.OrderPricingResult;
import com.sashia.ecommerce.promotion.engine.dto.AppliedPromotion;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class OrderMapper {

    private OrderMapper() {
    }

    public static Order toEntity(
            CheckoutRequest checkoutRequest,
            User user,
            DeliveryOption deliveryOption,
            List<ItemVariant> itemVariants,
            OrderPricingResult pricingResult,
            String orderNumber
    ) {
        Order order = new Order();
        Set<OrderDetails> orderDetails = toOrderDetails(order, itemVariants, pricingResult.lines());
        ItemType resolvedItemType = !itemVariants.isEmpty() && itemVariants.getFirst().getItem() != null
                ? itemVariants.getFirst().getItem().getItemType()
                : ItemType.PRODUCT;

        order.setUser(user);
        order.setOrderNumber(orderNumber);
        order.setItemType(resolvedItemType);
        order.setOrderDetails(orderDetails);
        order.setStatus(OrderStatusType.PENDING);
        order.setDeliveryOption(deliveryOption);
        order.setUserNote(checkoutRequest.description());
        order.setPricing(toPricingDetails(pricingResult));
        order.setDelivery(toDeliveryDetails(checkoutRequest, deliveryOption));

        return order;
    }

    public static OrderDTO toDTO(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getUser() != null ? order.getUser().getId() : null,
                order.getOrderNumber(),
                order.getPricing() != null ? order.getPricing().total() : BigDecimal.ZERO,
                order.getStatus(),
                order.getDescription() != null ? order.getDescription() : order.getUserNote(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    private static DeliveryDetails toDeliveryDetails(CheckoutRequest request, DeliveryOption deliveryOption) {
        return new DeliveryDetails(
                deliveryOption.getCode(),
                request.delivery().address(),
                request.delivery().receiverName(),
                request.delivery().receiverPhone(),
                request.delivery().receiverEmail()
        );
    }

    private static OrderDetails toOrderDetail(Order order, ItemVariant itemVariant, LinePricingResult linePricing) {
        OrderDetails orderDetails = new OrderDetails();
        orderDetails.setOrder(order);
        orderDetails.setChargeType(OrderChargeType.ITEM_VARIANT);
        orderDetails.setChargeTypeId(itemVariant.getId());
        orderDetails.setChargeTypeName(itemVariant.getItem().getTitle());
        orderDetails.setItemVariant(itemVariant);
        orderDetails.setUnitPrice(linePricing.unitPrice());
        orderDetails.setQuantity(linePricing.quantity());
        orderDetails.setSubtotal(linePricing.subtotal());
        orderDetails.setTaxRate(linePricing.taxRate());
        orderDetails.setTaxAmount(linePricing.taxAmount());
        orderDetails.setTotalDiscountAmount(linePricing.discountAmount());
        orderDetails.setTotal(linePricing.total());

        if (itemVariant.hasPromotion()) {
            orderDetails.setPromotions(
                    itemVariant.getAppliedPromotions()
                            .stream()
                            .map(AppliedPromotion::promotion)
                            .collect(Collectors.toUnmodifiableSet())
            );
        }

        return orderDetails;
    }

    private static Set<OrderDetails> toOrderDetails(
            Order order,
            List<ItemVariant> itemVariants,
            List<LinePricingResult> lineResults
    ) {
        Set<OrderDetails> details = new LinkedHashSet<>();

        for (int i = 0; i < itemVariants.size(); i++) {
            details.add(toOrderDetail(order, itemVariants.get(i), lineResults.get(i)));
        }

        return details;
    }

    private static PricingDetails toPricingDetails(OrderPricingResult pricingResult) {
        return new PricingDetails(
                pricingResult.currency(),
                pricingResult.subtotal(),
                pricingResult.deliveryCost(),
                pricingResult.taxAmount(),
                pricingResult.additionalCharges(),
                pricingResult.totalDiscountAmount(),
                pricingResult.total()
        );
    }
}
