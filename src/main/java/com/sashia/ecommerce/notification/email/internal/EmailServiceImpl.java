package com.sashia.ecommerce.notification.email.internal;

import com.sashia.ecommerce.notification.email.EmailProperties;
import com.sashia.ecommerce.notification.email.EmailService;
import com.sashia.ecommerce.notification.email.dto.SendEmailEvent;
import com.sashia.ecommerce.notification.email.gateway.EmailGateway;
import com.sashia.ecommerce.notification.email.gateway.EmailGatewayRegistry;
import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendRequest;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendResult;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.InvalidResourceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
class EmailServiceImpl implements EmailService {

    private final EmailProperties properties;
    private final EmailGatewayRegistry gatewayRegistry;

    @Override
    public void send(SendEmailEvent event) {
        if (!StringUtils.hasText(event.to())) {
            throw new InvalidResourceException("email.address.required");
        }

        EmailGatewayType provider = event.provider() != null ? event.provider() : properties.defaultProvider();
        EmailGateway gateway = gatewayRegistry.get(provider);

        EmailSendResult result = gateway.send(
                new EmailSendRequest(properties.from(), event.to(), event.subject(), event.body())
        );

        if (!result.successful()) {
            throw new BusinessRuleException("email.send.failed");
        }
    }

}
