package com.sashia.ecommerce.promotion.discount.type;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DiscountTypeRepository extends JpaRepository<DiscountType, Long> {

    Optional<DiscountType> findByCode(DiscountTypeCode code);

}
