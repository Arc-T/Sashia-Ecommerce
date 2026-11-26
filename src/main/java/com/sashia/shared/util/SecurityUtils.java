package com.sashia.shared.util;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    /* ******************************** CURRENT USER ********************************** */

    public static Long getCurrentUserId() {
        Authentication authentication = getRequiredAuthentication();
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            Number uid = jwt.getClaim("uid");
            return uid != null ? uid.longValue() : null;
        }
        return null;
    }

    public static String getCurrentUserVipGroup() {
        Authentication authentication = getRequiredAuthentication();
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getClaimAsString("vip");
        }
        return null;
    }

    public static String getCurrentUserUsername() {
        Authentication authentication = getRequiredAuthentication();
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getSubject();
        }
        return authentication.getName();
    }

    public static Collection<? extends GrantedAuthority> getAuthorities() {
        return getRequiredAuthentication().getAuthorities();
    }

    /* ******************************* AUTHENTICATION ********************************* */

    public static boolean isAuthenticated() {
        Authentication authentication = getAuthentication();
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    public static boolean isAnonymous() {
        return !isAuthenticated();
    }

    /* ******************************** AUTHORITIES *********************************** */

    public static boolean hasAuthority(String authority) {
        return getAuthorities().stream()
                .anyMatch(granted -> Objects.equals(granted.getAuthority(), authority));
    }

    public static boolean hasAnyAuthority(String... authorities) {
        return getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(List.of(authorities)::contains);
    }

    public static boolean hasNoneOfAuthorities(String... authorities) {
        return !hasAnyAuthority(authorities);
    }

    /* ********************************** INTERNAL ************************************ */

    private static Authentication getRequiredAuthentication() {
        Authentication authentication = getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new IllegalStateException("No authenticated user");
        }

        return authentication;
    }

    private static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

}
