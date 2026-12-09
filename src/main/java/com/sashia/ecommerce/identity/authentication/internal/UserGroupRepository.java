package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.authentication.UserGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface UserGroupRepository extends JpaRepository<UserGroup, Long> {

    Optional<UserGroup> findByName(String name);

}
