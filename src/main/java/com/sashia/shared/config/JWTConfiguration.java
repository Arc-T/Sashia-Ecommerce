package com.sashia.shared.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.util.Base64;
import com.sashia.shared.common.JwtProperties;
import com.sashia.shared.monitoring.SecurityMetersService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

@Configuration
public class JWTConfiguration {

    public static final MacAlgorithm JWT_ALGORITHM = MacAlgorithm.HS512;
    private static final Logger log = LoggerFactory.getLogger(JWTConfiguration.class);

    private final JwtProperties jwtProperties;

    public JWTConfiguration(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    @Bean
    JwtDecoder jwtDecoder(SecurityMetersService metersService) {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(getSecretKey()).macAlgorithm(JWT_ALGORITHM).build();
        return token -> {
            try {
                return jwtDecoder.decode(token);
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : "";
                if (msg.contains("Invalid signature")) {
                    log.warn("JWT validation failed: invalid signature");
                } else if (msg.contains("Jwt expired at")) {
                    metersService.trackTokenExpired();
                } else if (
                        msg.contains("Invalid JWT serialization") ||
                                msg.contains("Malformed token") ||
                                msg.contains("Invalid unsecured/JWS/JWE")
                ) {
                    metersService.trackTokenMalformed();
                    log.warn("JWT validation failed: malformed token");
                } else {
                    log.warn("JWT validation failed: {}", msg);
                }
                throw e;
            }
        };
    }

    @Bean
    JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(getSecretKey()));
    }

    private SecretKey getSecretKey() {
        if (!StringUtils.hasText(jwtProperties.secret())) {
            throw new IllegalStateException("Missing sashia.security.jwt.secret configuration");
        }
        byte[] keyBytes = Base64.from(jwtProperties.secret()).decode();
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, JWT_ALGORITHM.getName());
    }

}
