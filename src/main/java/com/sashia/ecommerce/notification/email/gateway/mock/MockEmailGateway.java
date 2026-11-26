package com.sashia.ecommerce.notification.email.gateway.mock;

import com.sashia.ecommerce.notification.email.gateway.AbstractEmailGateway;
import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendRequest;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendResult;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MockEmailGateway extends AbstractEmailGateway {

    @Override
    public EmailGatewayType type() {
        return EmailGatewayType.MOCK;
    }

    @Override
    protected EmailSendResult doSend(EmailSendRequest request) {
        String mockId = UUID.randomUUID().toString();
        logger().info("[MOCK_EMAIL] Sent to={} subject='{}'", request.to(), request.subject());
        return EmailSendResult.success(mockId);
    }

}
