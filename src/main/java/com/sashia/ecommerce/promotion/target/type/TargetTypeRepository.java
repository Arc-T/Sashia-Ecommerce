package com.sashia.ecommerce.promotion.target.type;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TargetTypeRepository extends JpaRepository<TargetType, Long> {

    Optional<TargetType> findByCode(TargetTypeCode code);

}
