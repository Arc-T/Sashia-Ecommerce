package com.sashia.ecommerce.identity.authentication.internal;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.sashia.ecommerce.identity.authentication.dto.LoginType;
import com.sashia.ecommerce.identity.authentication.dto.OtpSendResponse;
import com.sashia.ecommerce.identity.user.UserService;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.InvalidResourceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Service
class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(?:\\+98|0)?9\\d{9}$|^\\d{7,15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final SecureRandom random = new SecureRandom();
    private final OtpProperties properties;
    private final UserService userService;
    private final Map<LoginType, OtpSender> senders;
    private final Cache<String, OtpEntry> otpCache;

    OtpService(OtpProperties properties, UserService userService, List<OtpSender> senderList) {
        this.properties = properties;
        this.userService = userService;
        this.senders = new EnumMap<>(LoginType.class);
        for (OtpSender sender : senderList) {
            OtpSender prev = this.senders.put(sender.channel(), sender);
            if (prev != null) {
                throw new IllegalStateException("Duplicate OtpSender for channel " + sender.channel());
            }
        }
        this.otpCache = Caffeine.newBuilder()
                .expireAfterWrite(properties.ttlSeconds(), TimeUnit.SECONDS)
                .maximumSize(50_000)
                .build();
    }

    private static String cacheKey(LoginType channel, String identifier) {
        return channel.name() + ":" + identifier;
    }

    private static String mask(LoginType channel, String identifier) {
        if (channel == LoginType.EMAIL) {
            int at = identifier.indexOf('@');
            if (at <= 1) {
                return "***";
            }
            return identifier.charAt(0) + "***" + identifier.substring(at);
        }
        if (identifier.length() <= 4) {
            return "***";
        }
        return identifier.substring(0, 2) + "****" + identifier.substring(identifier.length() - 2);
    }

    OtpSendResponse issue(LoginType channel, String rawIdentifier) {
        OtpSender sender = requireSender(channel);
        String identifier = normalizeAndValidate(channel, rawIdentifier);
        String cacheKey = cacheKey(channel, identifier);

        Instant now = Instant.now();
        OtpEntry existing = otpCache.getIfPresent(cacheKey);
        if (existing != null && now.isBefore(existing.resendAllowedAt())) {
            throw new BusinessRuleException("auth.otp.cooldown");
        }

        if (userExistsForChannel(channel, identifier)) {
            String code = generateNumericCode(properties.codeLength());
            byte[] hash = hashOtp(cacheKey, code);
            OtpEntry entry = new OtpEntry(
                    hash,
                    now.plusSeconds(properties.ttlSeconds()),
                    now.plusSeconds(properties.resendCooldownSeconds()),
                    properties.maxAttempts()
            );
            otpCache.put(cacheKey, entry);
            sender.send(identifier, code, properties.ttlSeconds());
            log.info("[OTP] issued | channel={} to={}", channel, mask(channel, identifier));
        } else {
            // Preserve constant response & cooldown semantics without leaking whether the account exists.
            OtpEntry dummy = new OtpEntry(
                    new byte[0],
                    now.plusSeconds(properties.ttlSeconds()),
                    now.plusSeconds(properties.resendCooldownSeconds()),
                    0
            );
            otpCache.put(cacheKey, dummy);
            log.debug("[OTP] ignored unknown account | channel={} to={}", channel, mask(channel, identifier));
        }

        return new OtpSendResponse(
                channel,
                mask(channel, identifier),
                properties.ttlSeconds(),
                properties.resendCooldownSeconds()
        );
    }

    boolean verify(LoginType channel, String rawIdentifier, String rawCode) {
        if (channel != LoginType.SMS && channel != LoginType.EMAIL) {
            return false;
        }
        if (!StringUtils.hasText(rawIdentifier) || !StringUtils.hasText(rawCode)) {
            return false;
        }

        String identifier;
        try {
            identifier = normalizeAndValidate(channel, rawIdentifier);
        } catch (InvalidResourceException _) {
            return false;
        }

        String code = rawCode.trim();
        String cacheKey = cacheKey(channel, identifier);
        byte[] candidateHash = hashOtp(cacheKey, code);

        final boolean[] verified = {false};
        otpCache.asMap().computeIfPresent(cacheKey, (_, entry) -> {
            if (Instant.now().isAfter(entry.expiresAt()) || entry.remainingAttempts() <= 0 || entry.codeHash().length == 0) {
                return null;
            }
            if (MessageDigest.isEqual(entry.codeHash(), candidateHash)) {
                verified[0] = true;
                return null; // Burn strictly on first valid use
            }
            int nextRemaining = entry.remainingAttempts() - 1;
            if (nextRemaining <= 0) {
                return null; // Exhausted max verification attempts
            }
            return new OtpEntry(entry.codeHash(), entry.expiresAt(), entry.resendAllowedAt(), nextRemaining);
        });

        return verified[0];
    }

    String normalizeIdentifier(LoginType channel, String rawIdentifier) {
        return normalizeAndValidate(channel, rawIdentifier);
    }

    private OtpSender requireSender(LoginType channel) {
        if (channel == null || channel == LoginType.PASSWORD) {
            throw new InvalidResourceException("auth.otp.channel.unsupported");
        }
        OtpSender sender = senders.get(channel);
        if (sender == null) {
            throw new InvalidResourceException("auth.otp.channel.unsupported");
        }
        return sender;
    }

    private String normalizeAndValidate(LoginType channel, String raw) {
        if (!StringUtils.hasText(raw)) {
            throw new InvalidResourceException("auth.otp.identifier.required");
        }
        String trimmed = raw.trim();
        return switch (channel) {
            case SMS -> {
                if (!PHONE_PATTERN.matcher(trimmed).matches()) {
                    throw new InvalidResourceException("auth.otp.identifier.invalid");
                }
                yield trimmed;
            }
            case EMAIL -> {
                String normalized = trimmed.toLowerCase(Locale.ROOT);
                if (!EMAIL_PATTERN.matcher(normalized).matches()) {
                    throw new InvalidResourceException("auth.otp.identifier.invalid");
                }
                yield normalized;
            }
            case PASSWORD -> throw new InvalidResourceException("auth.otp.channel.unsupported");
        };
    }

    private boolean userExistsForChannel(LoginType channel, String identifier) {
        return switch (channel) {
            case SMS -> userService.existsByPhone(identifier);
            case EMAIL -> userService.existsByEmail(identifier);
            case PASSWORD -> false;
        };
    }

    private String generateNumericCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private byte[] hashOtp(String key, String code) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(key.getBytes(StandardCharsets.UTF_8));
            digest.update((byte) ':');
            digest.update(code.getBytes(StandardCharsets.UTF_8));
            digest.update((byte) ':');
            digest.update(properties.pepper().getBytes(StandardCharsets.UTF_8));
            return digest.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private record OtpEntry(
            byte[] codeHash,
            Instant expiresAt,
            Instant resendAllowedAt,
            int remainingAttempts
    ) {
    }

}
