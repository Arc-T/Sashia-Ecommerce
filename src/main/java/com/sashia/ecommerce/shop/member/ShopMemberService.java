package com.sashia.ecommerce.shop.member;

import java.util.List;

/**
 * Application service for managing shop team memberships.
 */
public interface ShopMemberService {

    /**
     * Add a user as a member of the specified shop and return the membership identifier.
     */
    Long addMember(Long shopId, Long userId, String description);

    /**
     * List all members belonging to the specified shop.
     */
    List<ShopMemberDTO> getMembers(Long shopId);

    /**
     * Remove a user's membership from the specified shop.
     */
    void removeMember(Long shopId, Long userId);

}
