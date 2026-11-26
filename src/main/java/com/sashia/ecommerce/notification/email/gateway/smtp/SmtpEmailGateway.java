package com.sashia.ecommerce.notification.email.gateway.smtp;

import com.sashia.ecommerce.notification.email.gateway.AbstractEmailGateway;
import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendRequest;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SmtpEmailGateway extends AbstractEmailGateway {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Override
    public EmailGatewayType type() {
        return EmailGatewayType.SMTP;
    }

    @Override
    protected EmailSendResult doSend(EmailSendRequest request) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            return EmailSendResult.failure("JavaMailSender is not configured");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(request.from());
        message.setTo(request.to());
        message.setSubject(request.subject());
        message.setText(request.body());

        mailSender.send(message);
        return EmailSendResult.success(UUID.randomUUID().toString());
    }

}
