package com.sashia.ecommerce.identity.authentication.internal;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component("userDetailsService")
class DefaultUserDetailsService implements UserDetailsService {

    private final UserAuthCache userAuthCache;

    @NonNull
    @Override
    public UserDetails loadUserByUsername(@NonNull String username) {
        UserAuthCache.CachedAuthUser cached = userAuthCache.loadByIdentifier(username.trim());
        if (cached == null) {
            throw new UsernameNotFoundException(username);
        }
        return cached.toUserDetails();
    }

}
