package com.sashia.ecommerce.promotion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion, Long>, JpaSpecificationExecutor<Promotion> {

    @Query("""
            SELECT DISTINCT p FROM Promotion p
                   JOIN FETCH p.type
                   JOIN FETCH p.scope
                   LEFT JOIN FETCH p.targetType ptt
                   LEFT JOIN FETCH p.conditions pc
                        LEFT JOIN FETCH pc.conditionType
                        LEFT JOIN FETCH pc.operator
                   LEFT JOIN FETCH p.targets pt
                   LEFT JOIN FETCH p.discount pd
                        LEFT JOIN FETCH pd.type
                   LEFT JOIN FETCH p.buyXGetY pb
            WHERE p.isActive = TRUE
            """)
    List<Promotion> findAllActivePromotions();

}
