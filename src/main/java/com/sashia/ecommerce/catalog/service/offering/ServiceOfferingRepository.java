package com.sashia.ecommerce.catalog.service.offering;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long>, JpaSpecificationExecutor<ServiceOffering> {

    @Query("""
            select distinct s from ServiceOffering s
                     join fetch s.item i
                     join fetch i.category
                     left join fetch i.itemVariants
                     where s.id = :id
            """)
    Optional<ServiceOffering> findByIdWithDetails(@Param("id") Long id);

}
