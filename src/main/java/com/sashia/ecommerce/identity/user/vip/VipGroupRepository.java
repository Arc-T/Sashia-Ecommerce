package com.sashia.ecommerce.identity.user.vip;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VipGroupRepository extends JpaRepository<VipGroup, Long> {

    Optional<VipGroup> findByName(String name);

}
