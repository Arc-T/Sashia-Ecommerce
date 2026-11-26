package com.sashia.ecommerce.ordering.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "order_charges", schema = "ordering")
public class OrderCharge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private OrderChargeType type;

    private BigDecimal cost;

    private String description;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /* ******************************* TABLE RELATIONS ******************************** */

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Order order;

    /* ********************************** HELPERS ************************************* */

    public BigDecimal getAmount() {
        return cost;
    }

    public void setAmount(BigDecimal cost) {
        this.cost = cost;
    }

}
