package com.sashia.ecommerce.promotion.condition;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConditionRepository extends JpaRepository<Condition, Long> {

    List<Condition> findByPromotionId(Long promotionId);

    void deleteByPromotionId(Long promotionId);

}
