package com.sashia.ecommerce.shop.member;

import com.sashia.ecommerce.identity.user.User;
import com.sashia.ecommerce.identity.user.UserService;
import com.sashia.ecommerce.shop.internal.Shop;
import com.sashia.ecommerce.shop.internal.ShopRepository;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ShopMemberServiceImpl implements ShopMemberService {

    private final UserService userService;
    private final ShopRepository shopRepository;
    private final ShopMemberRepository shopMemberRepository;

    @Override
    @Transactional
    public Long addMember(Long shopId, Long userId, String description) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("shop.not.found"));
        User user = userService.findEntityById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found"));

        if (shopMemberRepository.existsByShopIdAndUserId(shopId, userId)) {
            throw new BusinessRuleException("shop.member.already.exists");
        }

        ShopMember member = new ShopMember();
        member.setShop(shop);
        member.setUser(user);
        member.setDescription(description);
        return shopMemberRepository.save(member).getId();
    }

    @Override
    public List<ShopMemberDTO> getMembers(Long shopId) {
        if (!shopRepository.existsById(shopId)) {
            throw new ResourceNotFoundException("shop.not.found");
        }
        return shopMemberRepository.findAllByShopId(shopId).stream()
                .map(ShopMemberMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public void removeMember(Long shopId, Long userId) {
        ShopMember member = shopMemberRepository.findByShopIdAndUserId(shopId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("shop.member.not.found"));
        shopMemberRepository.delete(member);
    }

}
