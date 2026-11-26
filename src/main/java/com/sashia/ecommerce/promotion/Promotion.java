package com.sashia.ecommerce.promotion;

import com.sashia.ecommerce.ordering.order.Order;
import com.sashia.ecommerce.promotion.buyxgety.BuyXGetY;
import com.sashia.ecommerce.promotion.condition.Condition;
import com.sashia.ecommerce.promotion.coupon.Coupon;
import com.sashia.ecommerce.promotion.discount.Discount;
import com.sashia.ecommerce.promotion.scope.Scope;
import com.sashia.ecommerce.promotion.target.Target;
import com.sashia.ecommerce.promotion.target.type.TargetType;
import com.sashia.ecommerce.promotion.type.Type;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.SoftDeleteType;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "promotions", schema = "promotion")
@SoftDelete(strategy = SoftDeleteType.TIMESTAMP, columnName = "deleted_at")
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private Integer priority;

    private boolean isActive;

    private boolean isStackable;

    private LocalDateTime validFrom;

    private LocalDateTime validUntil;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at", insertable = false, updatable = false)
    private LocalDateTime deletedAt;

    /* **************************** FOREIGN-KEY RELATIONS ***************************** */

    @ManyToOne(fetch = FetchType.LAZY)
    private TargetType targetType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Scope scope;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Type type;

    /* ******************************* TABLE RELATIONS ******************************** */

    @OneToOne(fetch = FetchType.LAZY, mappedBy = "promotion")
    private Discount discount;

    @OneToOne(fetch = FetchType.LAZY, mappedBy = "promotion")
    private BuyXGetY buyXGetY;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "promotion")
    private Set<Target> targets = new LinkedHashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "promotion")
    private Set<Condition> conditions = new LinkedHashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "promotions")
    private Set<Order> orders = new LinkedHashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "promotion")
    private Set<Coupon> coupons = new LinkedHashSet<>();

}
