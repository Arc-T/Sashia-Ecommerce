package com.sashia.ecommerce.promotion.coupon;

import com.sashia.ecommerce.promotion.Promotion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.SoftDeleteType;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "coupons", schema = "promotion")
@SoftDelete(strategy = SoftDeleteType.TIMESTAMP, columnName = "deleted_at")
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    private Integer usageLimit;

    @Column(nullable = false)
    private int usageCount;

    private Integer usageLimitPerUser;

    @Column(nullable = false)
    private boolean isActive = true;

    private LocalDateTime validFrom;

    private LocalDateTime validUntil;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at", insertable = false, updatable = false)
    private LocalDateTime deletedAt;

    /* **************************** FOREIGN-KEY RELATIONS ***************************** */

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private Promotion promotion;

    /* ********************************** HELPERS ************************************* */

    public boolean isUsable() {
        LocalDateTime now = LocalDateTime.now();
        boolean active = isActive && (validFrom == null || !now.isBefore(validFrom))
                && (validUntil == null || !now.isAfter(validUntil));
        boolean withinUsageLimit = usageLimit == null || usageCount < usageLimit;
        return active && withinUsageLimit;
    }

}
