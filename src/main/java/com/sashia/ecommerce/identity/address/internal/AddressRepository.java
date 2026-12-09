package com.sashia.ecommerce.identity.address.internal;

import com.sashia.ecommerce.identity.address.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

interface AddressRepository extends JpaRepository<Address, Long> {

    @Query("""
            SELECT a FROM Address a
                   JOIN FETCH a.province
                   JOIN FETCH a.user
            WHERE a.id = :id
            """)
    Optional<Address> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT a FROM Address a
                   JOIN FETCH a.province
            WHERE a.user.id = :userId
            ORDER BY a.id DESC
            """)
    List<Address> findAllByUserIdWithProvince(@Param("userId") Long userId);

}
