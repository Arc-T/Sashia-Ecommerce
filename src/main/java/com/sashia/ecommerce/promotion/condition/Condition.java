package com.sashia.ecommerce.promotion.condition;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.condition.operator.ConditionOperator;
import com.sashia.ecommerce.promotion.condition.type.ConditionType;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "conditions", schema = "promotion")
public class Condition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String conditionValue;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /* **************************** FOREIGN-KEY RELATIONS ***************************** */

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private Promotion promotion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ConditionType conditionType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ConditionOperator operator;

    /* ********************************** HELPERS ************************************* */

    public ConditionTypeCode getConditionTypeCode() {
        return conditionType.getCode();
    }

}
