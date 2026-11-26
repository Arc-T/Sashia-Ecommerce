package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.authentication.AuthenticationService;
import com.sashia.ecommerce.identity.authentication.dto.*;
import com.sashia.shared.common.JwtProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class AuthenticationServiceImpl implements AuthenticationService {

    private final OtpService otpService;
    private final JwtEncoder jwtEncoder;
    private final UserAuthCache userAuthCache;
    private final JwtProperties jwtProperties;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthenticationResponse authenticate(LoginRequest request) {
        String identifier = request.username().trim();
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(identifier, request.password());

        Authentication authentication = authenticationManager.authenticate(authenticationToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserAuthCache.CachedAuthUser user = userAuthCache.loadByIdentifier(identifier);
        if (user == null) {
            throw new BadCredentialsException("Invalid credentials");
        }
        return new AuthenticationResponse(issueToken(user, authentication.getAuthorities(), "pwd", request.rememberMe()));
    }

    @Override
    public OtpSendResponse sendOtp(OtpSendRequest request) {
        return otpService.issue(request.channel(), request.identifier());
    }

    @Override
    public AuthenticationResponse verifyOtp(OtpVerifyRequest request) {
        OtpAuthenticationToken authRequest =
                new OtpAuthenticationToken(request.identifier(), request.code(), request.channel());

        Authentication authentication = authenticationManager.authenticate(authRequest);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String identifier = otpService.normalizeIdentifier(request.channel(), request.identifier());
        UserAuthCache.CachedAuthUser user = switch (request.channel()) {
            case SMS -> userAuthCache.loadByPhone(identifier);
            case EMAIL -> userAuthCache.loadByEmail(identifier);
            case PASSWORD -> throw new BadCredentialsException("Unsupported OTP channel");
        };
        if (user == null) {
            throw new BadCredentialsException("Invalid credentials");
        }
        String amr = request.channel() == LoginType.EMAIL ? "email_otp" : "sms_otp";
        return new AuthenticationResponse(issueToken(user, authentication.getAuthorities(), amr, request.rememberMe()));
    }

    /* ********************************** HELPERS ************************************* */

    private String issueToken(
            UserAuthCache.CachedAuthUser user,
            Collection<? extends GrantedAuthority> grantedAuthorities,
            String amr,
            boolean rememberMe
    ) {
        List<String> authorities = grantedAuthorities.stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        Instant now = Instant.now();
        long ttlSeconds = rememberMe ? jwtProperties.rememberMeTtlSeconds() : jwtProperties.accessTokenTtlSeconds();
        Instant validity = now.plus(ttlSeconds, ChronoUnit.SECONDS);

        JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.username())
                .issuer(jwtProperties.issuer())
                .issuedAt(now)
                .expiresAt(validity)
                .audience(List.of(jwtProperties.audience()))
                .claim("uid", user.id())
                .claim("vip", user.vipGroup())
                .claim("scp", authorities)
                .claim("amr", amr);

        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS512).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, builder.build())).getTokenValue();
    }

}
