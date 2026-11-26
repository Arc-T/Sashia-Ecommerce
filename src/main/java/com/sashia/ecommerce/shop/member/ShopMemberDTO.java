package com.sashia.ecommerce.shop.member;

import java.time.LocalDateTime;

public record ShopMemberDTO(
        Long id,
        Long shopId,
        Long userId,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ShopMemberDTO toDTO(ShopMember member) {
        return new ShopMemberDTO(
                member.getId(),
                member.getShop() != null ? member.getShop().getId() : null,
                member.getUser() != null ? member.getUser().getId() : null,
                member.getDescription(),
                member.getCreatedAt(),
                member.getUpdatedAt()
        );
    }
}
