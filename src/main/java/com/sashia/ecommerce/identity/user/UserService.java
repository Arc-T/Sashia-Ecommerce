package com.sashia.ecommerce.identity.user;

import com.sashia.ecommerce.identity.user.dto.UserDTO;

import java.util.Optional;

/**
 * Application service for managing users and identity lookups.
 */
public interface UserService {

    /**
     * Read a user summary by identifier.
     */
    Optional<UserDTO> read(Long id);

    /**
     * Read the authenticated user's profile summary.
     */
    Optional<UserDTO> readProfile(Long id);

    /**
     * Create a new user account and return its identifier.
     */
    Long create(UserDTO user);

    /**
     * Update mutable profile fields of an existing user.
     */
    void update(Long id, UserDTO user);

    /**
     * Soft-delete a user by identifier.
     */
    void delete(Long id);

    /**
     * Load the managed {@link User} entity by identifier for cross-module relations.
     */
    Optional<User> findEntityById(Long id);

    /**
     * Return a JPA reference proxy for the given user identifier.
     */
    User getReference(Long id);

    /**
     * Fetch a user by phone number together with roles, permissions, and VIP group.
     */
    Optional<User> findByPhoneWithAuthorities(String phone);

    /**
     * Fetch a user by email address (case-insensitive) with roles, permissions, and VIP group.
     */
    Optional<User> findByEmailWithAuthorities(String email);

    /**
     * Fetch a user by phone number or email address with roles, permissions, and VIP group.
     */
    Optional<User> findByIdentifierWithAuthorities(String identifier);

    /**
     * Check whether an active user exists for the given phone number.
     */
    boolean existsByPhone(String phone);

    /**
     * Check whether an active user exists for the given email address.
     */
    boolean existsByEmail(String email);

}
