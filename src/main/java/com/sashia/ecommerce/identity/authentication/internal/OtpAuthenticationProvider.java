package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.authentication.dto.LoginType;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class OtpAuthenticationProvider implements AuthenticationProvider {

    private final OtpService otpService;
    private final UserAuthCache userAuthCache;

    @Override
    public Authentication authenticate(@NonNull Authentication authentication) throws AuthenticationException {
        OtpAuthenticationToken token = (OtpAuthenticationToken) authentication;
        LoginType channel = token.getChannel();
        String rawIdentifier = token.getPrincipal() != null ? token.getPrincipal().toString() : null;
        String code = token.getCredentials() != null ? token.getCredentials().toString() : null;

        if (!otpService.verify(channel, rawIdentifier, code)) {
            throw new BadCredentialsException("Invalid verification code");
        }

        String identifier = otpService.normalizeIdentifier(channel, rawIdentifier);
        UserAuthCache.CachedAuthUser cached = switch (channel) {
            case SMS -> userAuthCache.loadByPhone(identifier);
            case EMAIL -> userAuthCache.loadByEmail(identifier);
            case PASSWORD -> throw new BadCredentialsException("Unsupported OTP channel");
        };

        if (cached == null) {
            throw new BadCredentialsException("Invalid credentials");
        }

        UserDetails principal = User.withUsername(cached.username())
                .password("")
                .authorities(cached.grantedAuthorities())
                .build();
        OtpAuthenticationToken authenticated =
                new OtpAuthenticationToken(principal, principal.getAuthorities(), channel);
        authenticated.setDetails(token.getDetails());
        return authenticated;
    }

    @Override
    public boolean supports(@NonNull Class<?> authentication) {
        return OtpAuthenticationToken.class.isAssignableFrom(authentication);
    }

}
