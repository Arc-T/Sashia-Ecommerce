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
            name = "scope_condition_types",
            schema = "promotion",
            joinColumns = @JoinColumn(name = "scope_id"),
            inverseJoinColumns = @JoinColumn(name = "condition_type_id")
    )
    private Set<ConditionType> conditionTypes = new LinkedHashSet<>();

}
