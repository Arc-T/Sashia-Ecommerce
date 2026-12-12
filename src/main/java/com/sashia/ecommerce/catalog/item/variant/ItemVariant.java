package com.sashia.ecommerce.catalog.item.variant;

import com.sashia.ecommerce.catalog.attribute.Attribute;
import com.sashia.ecommerce.catalog.attribute.internal.AttributeValue;
import com.sashia.ecommerce.catalog.item.Item;
import com.sashia.ecommerce.catalog.item.internal.ItemVariantAttributeValue;
import com.sashia.ecommerce.catalog.item.variant.status.ItemVariantStatusCode;
import com.sashia.ecommerce.ordering.order.OrderDetails;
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
@Table(name = "item_variants", schema = "catalog")
public class ItemVariant implements Promotable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer stock;

    @Enumerated(EnumType.STRING)
    private ItemVariantStatusCode status;

    @Enumerated(EnumType.STRING)
    private CurrencyCode currency;

    private BigDecimal unitPrice;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at", insertable = false, updatable = false)
    private LocalDateTime deletedAt;

    /* **************************** FOREIGN-KEY RELATIONS ***************************** */

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private Item item;

    /* ******************************* TABLE RELATIONS ******************************** */

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "itemVariant", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ItemVariantAttributeValue> itemVariantAttributeValues = new LinkedHashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "itemVariant")
    private Set<OrderDetails> orderDetails = new LinkedHashSet<>();

    /* ********************************** TRANSIENT *********************************** */

    @Transient
    private Integer quantity;

    @Transient
    private List<AppliedPromotion> appliedPromotions = new ArrayList<>();

    /* ********************************** HELPERS ************************************* */

    @Override
    @Transient
    public Integer getQuantity() {
        return quantity == null ? 1 : quantity;
    }

    public boolean hasAnyAttributeId(Set<Long> attributeIds) {
        if (itemVariantAttributeValues == null || attributeIds == null || attributeIds.isEmpty()) {
            return false;
        }
        return itemVariantAttributeValues.stream()
                .anyMatch(ivav -> ivav.getAttribute() != null && attributeIds.contains(ivav.getAttribute().getId()));
    }

    public boolean hasAnyAttributeValueId(Set<Long> attributeValueIds) {
        if (itemVariantAttributeValues == null || attributeValueIds == null || attributeValueIds.isEmpty()) {
            return false;
        }
        return itemVariantAttributeValues.stream()
                .anyMatch(ivav -> ivav.getAttributeValue() != null && attributeValueIds.contains(ivav.getAttributeValue().getId()));
    }

    public void addAttributeValue(Attribute attribute, AttributeValue value) {
        ItemVariantAttributeValue link = new ItemVariantAttributeValue();
        link.setItemVariant(this);
        link.setAttribute(attribute);
        link.setAttributeValue(value);
        itemVariantAttributeValues.add(link);
    }

    @Override
    @Transient
    public void addAppliedPromotion(AppliedPromotion appliedPromotion) {
        getAppliedPromotions().add(appliedPromotion);
    }

}
