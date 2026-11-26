package com.sashia.ecommerce.notification.sms.internal;

import com.sashia.ecommerce.notification.sms.SmsService;
import com.sashia.ecommerce.notification.sms.dto.SendSmsEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class SmsEventListener {

    private final SmsService smsService;

    @ApplicationModuleListener
    void on(SendSmsEvent event) {
        smsService.send(event);
    }

}
