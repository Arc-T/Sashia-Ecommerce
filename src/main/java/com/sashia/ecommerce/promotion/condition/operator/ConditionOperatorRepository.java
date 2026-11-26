package com.sashia.ecommerce.promotion.condition.operator;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConditionOperatorRepository extends JpaRepository<ConditionOperator, Long> {

    Optional<ConditionOperator> findByCode(ConditionOperatorCode code);

}
