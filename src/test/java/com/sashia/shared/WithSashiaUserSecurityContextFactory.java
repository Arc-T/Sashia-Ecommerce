package com.sashia.shared;

import org.jspecify.annotations.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.test.context.support.WithSecurityContextFactory;

import java.util.Arrays;
import java.util.List;

public class WithSashiaUserSecurityContextFactory implements WithSecurityContextFactory<WithDefaultUser> {

    @NonNull
    @Override
    public SecurityContext createSecurityContext(WithDefaultUser annotation) {
        List<SimpleGrantedAuthority> authorities = Arrays.stream(annotation.authorities())
                .map(SimpleGrantedAuthority::new)
                .toList();

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(annotation.username())
                .claim("uid", annotation.userId())
                .claim("vip", "1")
                .claim("scp", Arrays.asList(annotation.authorities()))
                .build();

        Authentication auth = new JwtAuthenticationToken(jwt, authorities, annotation.username());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        return context;
    }

}
