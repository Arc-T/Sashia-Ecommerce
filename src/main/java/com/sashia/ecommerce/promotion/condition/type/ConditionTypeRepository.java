package com.sashia.ecommerce.promotion.condition.type;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConditionTypeRepository extends JpaRepository<ConditionType, Long> {

    Optional<ConditionType> findByCode(ConditionTypeCode code);

}
