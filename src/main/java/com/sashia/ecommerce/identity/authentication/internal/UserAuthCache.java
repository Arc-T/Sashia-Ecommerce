package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.user.User;
import com.sashia.ecommerce.identity.user.UserService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserAuthCache {

    private final UserService userService;

    @Cacheable(cacheNames = "user-auth", key = "'id:' + #identifier.toLowerCase()", unless = "#result == null")
    public CachedAuthUser loadByIdentifier(String identifier) {
        return toCached(userService.findByIdentifierWithAuthorities(identifier));
    }

    @Cacheable(cacheNames = "user-auth", key = "'phone:' + #phone", unless = "#result == null")
    public CachedAuthUser loadByPhone(String phone) {
        return toCached(userService.findByPhoneWithAuthorities(phone));
    }

    @Cacheable(cacheNames = "user-auth", key = "'email:' + #email.toLowerCase()", unless = "#result == null")
    public CachedAuthUser loadByEmail(String email) {
        return toCached(userService.findByEmailWithAuthorities(email));
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "user-auth", key = "'phone:' + #phone", condition = "#phone != null"),
            @CacheEvict(cacheNames = "user-auth", key = "'id:' + #phone.toLowerCase()", condition = "#phone != null"),
            @CacheEvict(cacheNames = "user-auth", key = "'email:' + #email.toLowerCase()", condition = "#email != null"),
            @CacheEvict(cacheNames = "user-auth", key = "'id:' + #email.toLowerCase()", condition = "#email != null")
    })
    public void evictUser(@Nullable String phone, @Nullable String email) {
    }

    private static CachedAuthUser toCached(Optional<User> maybeUser) {
        if (maybeUser.isEmpty()) {
            return null;
        }
        User user = maybeUser.get();
        List<String> authorities = user.getUserGroup().getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .toList();
        return new CachedAuthUser(
                user.getId(),
                user.getPhone(),
                user.getFirstName(),
                user.getLastName(),
                user.getPassword(),
                authorities,
                user.getVipGroup().name()
        );
    }

    public record CachedAuthUser(
            Long id,
            String username,
            String firstName,
            String lastName,
            String password,
            List<String> authorities,
            String vipGroup
    ) {
        List<SimpleGrantedAuthority> grantedAuthorities() {
            return authorities.stream().map(SimpleGrantedAuthority::new).toList();
        }

        UserDetails toUserDetails() {
            return org.springframework.security.core.userdetails.User
                    .withUsername(username)
                    .password(password != null ? password : "")
                    .authorities(grantedAuthorities())
                    .build();
        }
    }
}
