package com.sashia.ecommerce.promotion.scope;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ScopeRepository extends JpaRepository<Scope, Long> {

    Optional<Scope> findByCode(ScopeCode code);

}
