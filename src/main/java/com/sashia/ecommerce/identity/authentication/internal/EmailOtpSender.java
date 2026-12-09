package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.authentication.dto.LoginType;
import com.sashia.ecommerce.notification.email.EmailService;
import com.sashia.ecommerce.notification.email.dto.SendEmailEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class EmailOtpSender implements OtpSender {

    private static final String OTP_TEMPLATE = "OTP";

    private final EmailService emailService;

    @Override
    public LoginType channel() {
        return LoginType.EMAIL;
    }

    @Override
    public void send(String destination, String code, long ttlSeconds) {
        emailService.send(new SendEmailEvent(destination, OTP_TEMPLATE, code, String.valueOf(ttlSeconds)));
    }

}
