package com.sashia.ecommerce.notification.sms.gateway.mock;

import com.sashia.ecommerce.notification.sms.gateway.AbstractSmsGateway;
import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayType;
import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendRequest;
import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendResult;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MockSmsGateway extends AbstractSmsGateway {

    @Override
    public SmsGatewayType type() {
        return SmsGatewayType.MOCK;
    }

    @Override
    protected SmsSendResult doSend(SmsSendRequest request) {
        String mockId = UUID.randomUUID().toString();
        logger().info("[MOCK_SMS] Sent to={} text='{}'", request.to(), request.text());
        return SmsSendResult.success(mockId, "MOCK_SUCCESS");
    }

}
