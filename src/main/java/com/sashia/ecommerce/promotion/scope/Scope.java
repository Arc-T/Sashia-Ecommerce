package com.sashia.ecommerce.promotion.scope;

import com.sashia.ecommerce.promotion.condition.type.ConditionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

// What is being evaluated?
@Getter
@Setter
@Entity
@Table(name = "scopes", schema = "promotion")
public class Scope {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private ScopeCode code;

    private String title;

    private String description;

    @CreationTimestamp
    private LocalDateTime createdAt;

    /* ******************************* TABLE RELATIONS ******************************** */

    @ManyToMany
    @JoinTable(
            name = "promotion_level_condition_types",
            schema = "promotion",
            joinColumns = @JoinColumn(name = "promotion_level_id"),
            inverseJoinColumns = @JoinColumn(name = "promotion_condition_type_id")
    )
    private Set<ConditionType> conditionTypes = new LinkedHashSet<>();

}
