package com.sashia.ecommerce.identity.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("""
            SELECT u FROM User u
                   JOIN FETCH u.vipGroup
                   JOIN FETCH u.userGroup ug
                        LEFT JOIN FETCH ug.roles r
                             LEFT JOIN FETCH r.permissions
            WHERE u.phone = :phone
            """)
    Optional<User> findByPhoneWithAuthorities(@Param("phone") String phone);

    @Query("""
            SELECT u FROM User u
                   JOIN FETCH u.vipGroup
                   JOIN FETCH u.userGroup ug
                        LEFT JOIN FETCH ug.roles r
                             LEFT JOIN FETCH r.permissions
            WHERE LOWER(u.email) = LOWER(:email)
            """)
    Optional<User> findByEmailWithAuthorities(@Param("email") String email);

    @Query("""
            SELECT u FROM User u
                   JOIN FETCH u.vipGroup
                   JOIN FETCH u.userGroup ug
                        LEFT JOIN FETCH ug.roles r
                             LEFT JOIN FETCH r.permissions
            WHERE u.phone = :identifier OR LOWER(u.email) = LOWER(:identifier)
            """)
    Optional<User> findByIdentifierWithAuthorities(@Param("identifier") String identifier);

    boolean existsByPhone(String phone);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

}
