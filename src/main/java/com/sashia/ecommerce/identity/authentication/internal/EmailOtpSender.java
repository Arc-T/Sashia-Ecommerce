package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.authentication.dto.LoginType;
import com.sashia.ecommerce.notification.email.EmailService;
import com.sashia.ecommerce.notification.email.dto.SendEmailEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
class EmailOtpSender implements OtpSender {

    private final EmailService emailService;
    private final MessageSource messageSource;

    @Override
    public LoginType channel() {
        return LoginType.EMAIL;
    }

    @Override
    public void send(String destination, String code, long ttlSeconds) {
        Locale locale = LocaleContextHolder.getLocale();
        String subject = messageSource.getMessage("auth.otp.email.subject", null, "Verification code", locale);
        String body = messageSource.getMessage(
                "auth.otp.email.body",
                new Object[]{code, ttlSeconds},
                "Your verification code is: " + code,
                locale
        );
        emailService.send(new SendEmailEvent(destination, subject, body));
    }

}
