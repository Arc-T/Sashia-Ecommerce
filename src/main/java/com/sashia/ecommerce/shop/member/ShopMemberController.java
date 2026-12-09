package com.sashia.ecommerce.shop.member;

import com.sashia.ecommerce.shop.member.dto.ShopMemberCreateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/shops/{shopId}/members")
class ShopMemberController {

    private final ShopMemberService shopMemberService;

    @GetMapping
    @PreAuthorize("hasAuthority('READ_SHOP')")
    ResponseEntity<List<ShopMemberDTO>> readAll(@PathVariable Long shopId) {
        return ResponseEntity.ok(shopMemberService.getMembers(shopId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('UPDATE_SHOP')")
    ResponseEntity<Void> addMember(@PathVariable Long shopId, @RequestBody @Valid ShopMemberCreateRequest request) {
        Long memberId = shopMemberService.addMember(shopId, request.userId(), request.description());
        return ResponseEntity.created(URI.create("/shops/" + shopId + "/members/" + memberId)).build();
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority('UPDATE_SHOP')")
    ResponseEntity<Void> removeMember(@PathVariable Long shopId, @PathVariable Long userId) {
        shopMemberService.removeMember(shopId, userId);
        return ResponseEntity.noContent().build();
    }

}
