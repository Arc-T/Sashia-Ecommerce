package com.sashia.ecommerce.billing.invoice.internal;

import com.sashia.ecommerce.billing.invoice.Invoice;
import com.sashia.ecommerce.billing.invoice.InvoiceCharge;
import com.sashia.ecommerce.billing.invoice.InvoiceChargeType;
import com.sashia.ecommerce.billing.invoice.InvoiceItem;
import com.sashia.ecommerce.billing.invoice.dto.InvoiceChargeResponse;
import com.sashia.ecommerce.billing.invoice.dto.InvoiceItemResponse;
import com.sashia.ecommerce.billing.invoice.dto.InvoiceResponse;
import com.sashia.ecommerce.catalog.item.dto.ItemType;
import com.sashia.ecommerce.ordering.delivery.DeliveryDetails;
import com.sashia.ecommerce.ordering.order.Order;
import com.sashia.ecommerce.ordering.order.OrderCharge;
import com.sashia.ecommerce.ordering.order.OrderChargeType;
import com.sashia.ecommerce.ordering.order.OrderDetails;
import com.sashia.ecommerce.ordering.order.PricingDetails;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

final class InvoiceMapper {

    private InvoiceMapper() {
    }

    static Invoice toEntity(Order order, String invoiceNumber) {
        DeliveryDetails delivery = order.getDelivery();
        String customerName = delivery != null && StringUtils.hasText(delivery.receiverName())
                ? delivery.receiverName()
                : fallbackUserName(order);
        String customerPhone = delivery != null && StringUtils.hasText(delivery.receiverPhone())
                ? delivery.receiverPhone()
                : (order.getUser() != null && order.getUser().getPhone() != null ? order.getUser().getPhone() : "-");
        String customerEmail = delivery != null && StringUtils.hasText(delivery.receiverEmail())
                ? delivery.receiverEmail()
                : (order.getUser() != null && StringUtils.hasText(order.getUser().getEmail()) ? order.getUser().getEmail() : "-");
        String billingAddress = delivery != null && StringUtils.hasText(delivery.deliveryAddress())
                ? delivery.deliveryAddress()
                : "-";

        Invoice invoice = new Invoice();
        invoice.setOrder(order);
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setPricingDetails(order.getPricing());
        invoice.setBillingAddress(billingAddress);
        invoice.setCustomerName(customerName);
        invoice.setCustomerEmail(customerEmail);
        invoice.setCustomerPhone(customerPhone);
        invoice.setNote(order.getDescription() != null ? order.getDescription() : order.getUserNote());

        if (order.getOrderDetails() != null) {
            for (OrderDetails detail : order.getOrderDetails()) {
                invoice.getItems().add(toItemEntity(invoice, detail));
            }
        }
        if (order.getOrderCharges() != null) {
            for (OrderCharge orderCharge : order.getOrderCharges()) {
                invoice.getCharges().add(toChargeEntity(invoice, orderCharge));
            }
        }

        return invoice;
    }

    static InvoiceResponse toResponse(Invoice invoice) {
        PricingDetails p = invoice.getPricingDetails();
        List<InvoiceItemResponse> items = invoice.getItems().stream()
                .sorted(Comparator.comparing(InvoiceItem::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(InvoiceMapper::toItemResponse)
                .toList();
        List<InvoiceChargeResponse> charges = invoice.getCharges().stream()
                .sorted(Comparator.comparing(InvoiceCharge::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(InvoiceMapper::toChargeResponse)
                .toList();

        return new InvoiceResponse(
                invoice.getId(),
                invoice.getOrder() != null ? invoice.getOrder().getId() : invoice.getOrderId(),
                invoice.getInvoiceNumber(),
                p != null ? p.currency() : null,
                p != null ? p.subtotal() : BigDecimal.ZERO,
                p != null ? p.deliveryCost() : BigDecimal.ZERO,
                p != null ? p.tax() : BigDecimal.ZERO,
                p != null ? p.additionalCharges() : BigDecimal.ZERO,
                p != null ? p.discount() : BigDecimal.ZERO,
                p != null ? p.total() : BigDecimal.ZERO,
                invoice.getBillingAddress(),
                invoice.getCustomerName(),
                invoice.getCustomerEmail(),
                invoice.getCustomerPhone(),
                invoice.getNote(),
                invoice.getIssuedAt(),
                items,
                charges
        );
    }

    private static InvoiceItem toItemEntity(Invoice invoice, OrderDetails detail) {
        String itemName = StringUtils.hasText(detail.getChargeTypeName()) ? detail.getChargeTypeName() : "Item";
        String variantName = detail.getItemVariant() != null && detail.getItemVariant().getId() != null
                ? "Variant #" + detail.getItemVariant().getId()
                : itemName;

        InvoiceItem item = new InvoiceItem();
        item.setInvoice(invoice);
        item.setItemType(ItemType.PRODUCT);
        item.setItemName(itemName);
        item.setItemVariantName(variantName);
        item.setQuantity(detail.getQuantity() != null ? detail.getQuantity() : 1);
        item.setUnitPrice(zeroIfNull(detail.getUnitPrice()));
        item.setSubtotal(zeroIfNull(detail.getSubtotal()));
        item.setTaxRate(zeroIfNull(detail.getTaxRate()));
        item.setTaxAmount(zeroIfNull(detail.getTaxAmount()));
        item.setDiscountAmount(zeroIfNull(detail.getTotalDiscountAmount()));
        item.setTotal(zeroIfNull(detail.getTotal()));
        item.setDescription(detail.getDescription());
        return item;
    }

    private static InvoiceCharge toChargeEntity(Invoice invoice, OrderCharge orderCharge) {
        InvoiceCharge charge = new InvoiceCharge();
        charge.setInvoice(invoice);
        charge.setType(mapChargeType(orderCharge.getType()));
        charge.setAmount(zeroIfNull(orderCharge.getAmount()));
        charge.setDescription(orderCharge.getDescription());
        return charge;
    }

    private static InvoiceChargeType mapChargeType(OrderChargeType type) {
        if (type == null) {
            return InvoiceChargeType.OTHER;
        }
        return switch (type) {
            case PACKAGING -> InvoiceChargeType.PACKAGING;
            case SHIPPING -> InvoiceChargeType.SHIPPING;
            case ITEM_VARIANT -> InvoiceChargeType.OTHER;
        };
    }

    private static InvoiceItemResponse toItemResponse(InvoiceItem item) {
        return new InvoiceItemResponse(
                item.getId(),
                item.getItemType(),
                item.getItemName(),
                item.getItemVariantName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal(),
                item.getTaxRate(),
                item.getTaxAmount(),
                item.getDiscountAmount(),
                item.getTotal(),
                item.getDescription()
        );
    }

    private static InvoiceChargeResponse toChargeResponse(InvoiceCharge charge) {
        return new InvoiceChargeResponse(
                charge.getId(),
                charge.getType(),
                charge.getAmount(),
                charge.getDescription()
        );
    }

    private static String fallbackUserName(Order order) {
        if (order.getUser() == null) {
            return "Customer";
        }
        String full = ((order.getUser().getFirstName() != null ? order.getUser().getFirstName() : "") + " "
                + (order.getUser().getLastName() != null ? order.getUser().getLastName() : "")).trim();
        return StringUtils.hasText(full) ? full : "Customer";
    }

    private static BigDecimal zeroIfNull(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

}
