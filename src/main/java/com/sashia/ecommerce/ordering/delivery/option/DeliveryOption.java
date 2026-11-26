package com.sashia.ecommerce.ordering.delivery.option;

import com.sashia.ecommerce.catalog.item.dto.ItemType;
import com.sashia.ecommerce.ordering.delivery.DeliveryStatus;
import com.sashia.ecommerce.ordering.order.Order;
import com.sashia.ecommerce.pricing.CurrencyCode;
import com.sashia.ecommerce.promotion.Promotable;
import com.sashia.ecommerce.promotion.engine.dto.AppliedPromotion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "delivery_options", schema = "ordering")
public class DeliveryOption implements Promotable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private DeliveryMethod code;

    @Enumerated(EnumType.STRING)
    private ItemType itemType;

    @Enumerated(EnumType.STRING)
    private CurrencyCode currency;

    private BigDecimal cost;

    private String description;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /* ******************************* TABLE RELATIONS ******************************** */

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "deliveryOption")
    private Set<Order> orders = new LinkedHashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "deliveryOption")
    private Set<DeliveryStatus> deliveryStatuses = new LinkedHashSet<>();

    /* ********************************** TRANSIENT *********************************** */

    @Transient
    private List<AppliedPromotion> appliedPromotions = new ArrayList<>();

    /* ********************************** HELPERS ************************************* */

    @Override
    public Integer getQuantity() {
        return 1;
    }

    @Override
    public BigDecimal getUnitPrice() {
        return cost;
    }

    @Override
    public void addAppliedPromotion(AppliedPromotion appliedPromotion) {
        this.appliedPromotions.add(appliedPromotion);
    }

}
