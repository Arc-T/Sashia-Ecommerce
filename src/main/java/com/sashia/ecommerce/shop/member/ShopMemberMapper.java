package com.sashia.ecommerce.shop.member;

final class ShopMemberMapper {

    private ShopMemberMapper() {
    }

    static ShopMemberDTO toDTO(ShopMember member) {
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
