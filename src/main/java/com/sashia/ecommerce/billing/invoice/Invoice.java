package com.sashia.ecommerce.billing.invoice;

import com.sashia.ecommerce.ordering.order.Order;
import com.sashia.ecommerce.ordering.order.PricingDetails;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "invoices", schema = "billing")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", insertable = false, updatable = false)
    private Long orderId;

    private String invoiceNumber;

    @Embedded
    @AttributeOverride(name = "deliveryCost", column = @Column(name = "shipping_cost"))
    private PricingDetails pricingDetails;

    private String billingAddress;

    private String customerName;

    private String customerEmail;

    private String customerPhone;

    private String note;

    @CreationTimestamp
    private LocalDateTime issuedAt;

    /* **************************** FOREIGN-KEY RELATIONS ***************************** */

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Order order;

    /* ******************************* TABLE RELATIONS ******************************** */

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<InvoiceItem> items = new LinkedHashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<InvoiceCharge> charges = new LinkedHashSet<>();

}
