package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.authentication.dto.LoginType;
import com.sashia.ecommerce.notification.sms.SmsService;
import com.sashia.ecommerce.notification.sms.dto.SendSmsEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class SmsOtpSender implements OtpSender {

    private static final String OTP_TEMPLATE = "OTP";

    private final SmsService smsService;

    @Override
    public LoginType channel() {
        return LoginType.SMS;
    }

    @Override
    public void send(String destination, String code, long ttlSeconds) {
        smsService.send(new SendSmsEvent(destination, OTP_TEMPLATE, code));
    }

}
