package com.sashia.ecommerce.notification.email.internal;

import com.sashia.ecommerce.notification.email.EmailService;
import com.sashia.ecommerce.notification.email.dto.SendEmailEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class EmailEventListener {

    private final EmailService emailService;

    @ApplicationModuleListener
    void on(SendEmailEvent event) {
        emailService.send(event);
    }

}
