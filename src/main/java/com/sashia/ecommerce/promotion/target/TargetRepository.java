package com.sashia.ecommerce.promotion.target;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TargetRepository extends JpaRepository<Target, Long> {

    List<Target> findByPromotionId(Long promotionId);

    void deleteByPromotionId(Long promotionId);

}
